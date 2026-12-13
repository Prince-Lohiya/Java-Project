package com.studentrank.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.studentrank.exception.DuplicateStudentException;
import com.studentrank.exception.InvalidMarksException;
import com.studentrank.exception.ValidationException;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.GradingRule;
import com.studentrank.model.MarksEntry;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;
import com.studentrank.model.Subject;
import com.studentrank.service.ConfigurableGradingStrategy;
import com.studentrank.service.DashboardAnalyticsService;
import com.studentrank.service.GradeCalculator;
import com.studentrank.service.MarksCalculator;
import com.studentrank.service.RankingService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository coordinating SQLite CRUD operations, validation, calculations, and analytics.
 * Demonstrates Lab 4 (Validation exceptions), Lab 5 (Collections), Lab 7 (Streams), and Lab 11 (SQLite CRUD).
 */
public class StudentRepository {
    private static StudentRepository instance;

    private final StudentRankDbHelper dbHelper;
    private final RankingService rankingService;
    private final DashboardAnalyticsService analyticsService;

    private StudentRepository(Context context) {
        this.dbHelper = new StudentRankDbHelper(context.getApplicationContext());
        this.rankingService = new RankingService();
        this.analyticsService = new DashboardAnalyticsService(rankingService);
    }

    public static synchronized StudentRepository getInstance(Context context) {
        if (instance == null) {
            instance = new StudentRepository(context);
        }
        return instance;
    }

    // ==================== GRADING RULES ====================

    public ConfigurableGradingStrategy getGradingStrategy() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<GradingRule> rules = new ArrayList<>();
        try (Cursor c = db.query(
                StudentRankDbHelper.TABLE_GRADING_RULES,
                null, null, null, null, null,
                StudentRankDbHelper.COL_SORT_ORDER + " ASC")) {
            while (c.moveToNext()) {
                rules.add(new GradingRule(
                        c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_GRADE)),
                        c.getDouble(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_MIN_PCT)),
                        c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_DESCRIPTION))
                ));
            }
        }
        double minPass = getMinPassPercentage();
        if (rules.isEmpty()) {
            return new ConfigurableGradingStrategy();
        }
        return new ConfigurableGradingStrategy(rules, minPass);
    }

    public double getMinPassPercentage() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(
                StudentRankDbHelper.TABLE_SETTINGS,
                new String[]{StudentRankDbHelper.COL_SETTING_VALUE},
                StudentRankDbHelper.COL_SETTING_KEY + " = ?",
                new String[]{"min_pass_percentage"},
                null, null, null)) {
            if (c.moveToFirst()) {
                return Double.parseDouble(c.getString(0));
            }
        } catch (NumberFormatException ignored) {
        }
        return 40.0;
    }

    public void updateMinPassPercentage(double minPassPercentage) throws ValidationException {
        if (minPassPercentage < 1 || minPassPercentage > 99) {
            throw new ValidationException("Minimum pass percentage must be between 1 and 99.");
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put(StudentRankDbHelper.COL_SETTING_KEY, "min_pass_percentage");
            cv.put(StudentRankDbHelper.COL_SETTING_VALUE, String.valueOf(minPassPercentage));
            db.insertWithOnConflict(StudentRankDbHelper.TABLE_SETTINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);

            // Also update grade C threshold if minPassPercentage changed
            ContentValues cGrade = new ContentValues();
            cGrade.put(StudentRankDbHelper.COL_MIN_PCT, minPassPercentage);
            cGrade.put(StudentRankDbHelper.COL_DESCRIPTION,
                    String.format("Pass (%.0f%% - 49.99%%)", minPassPercentage));
            db.update(StudentRankDbHelper.TABLE_GRADING_RULES, cGrade,
                    StudentRankDbHelper.COL_GRADE + " = ?", new String[]{"C"});

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public MarksCalculator createMarksCalculator() {
        ConfigurableGradingStrategy strategy = getGradingStrategy();
        return new MarksCalculator(new GradeCalculator(strategy), strategy.getMinPassPercentage());
    }

    // ==================== STUDENTS CRUD ====================

    public long addStudent(Student student) throws ValidationException, DuplicateStudentException {
        validateStudentFields(student);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        if (existsStudentIdOrUsn(db, student.getStudentId(), student.getUsn(), -1L)) {
            throw new DuplicateStudentException(
                    "A student with ID '" + student.getStudentId() + "' or USN '" + student.getUsn() + "' already exists.");
        }

        ContentValues cv = toStudentContentValues(student);
        long id = db.insert(StudentRankDbHelper.TABLE_STUDENTS, null, cv);
        if (id == -1) {
            throw new ValidationException("Failed to insert student into SQLite database.");
        }
        student.setDbId(id);
        return id;
    }

    public void updateStudent(Student student) throws ValidationException, DuplicateStudentException {
        if (student.getDbId() <= 0) {
            throw new ValidationException("Invalid student record reference.");
        }
        validateStudentFields(student);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        if (existsStudentIdOrUsn(db, student.getStudentId(), student.getUsn(), student.getDbId())) {
            throw new DuplicateStudentException(
                    "Another student already uses ID '" + student.getStudentId() + "' or USN '" + student.getUsn() + "'.");
        }

        ContentValues cv = toStudentContentValues(student);
        db.update(
                StudentRankDbHelper.TABLE_STUDENTS,
                cv,
                StudentRankDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(student.getDbId())}
        );
    }

    public void deleteStudent(long studentDbId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(
                StudentRankDbHelper.TABLE_STUDENTS,
                StudentRankDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(studentDbId)}
        );
    }

    public Student getStudentById(long studentDbId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(
                StudentRankDbHelper.TABLE_STUDENTS,
                null,
                StudentRankDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(studentDbId)},
                null, null, null)) {
            if (c.moveToFirst()) {
                return readStudent(c);
            }
        }
        return null;
    }

    public List<Student> getAllStudents() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Student> list = new ArrayList<>();
        try (Cursor c = db.query(
                StudentRankDbHelper.TABLE_STUDENTS,
                null, null, null, null, null,
                StudentRankDbHelper.COL_NAME + " COLLATE NOCASE ASC")) {
            while (c.moveToNext()) {
                list.add(readStudent(c));
            }
        }
        return list;
    }

    public String generateNextStudentId() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        long nextNum = 101;
        try (Cursor c = db.rawQuery("SELECT COUNT(*), IFNULL(MAX(" + StudentRankDbHelper.COL_ID + "), 0) FROM "
                + StudentRankDbHelper.TABLE_STUDENTS, null)) {
            if (c.moveToFirst()) {
                long maxId = c.getLong(1);
                nextNum = 101 + maxId;
            }
        }
        String candidate = "STU-" + nextNum;
        while (existsStudentIdOrUsn(db, candidate, "__NONE__", -1L)) {
            nextNum++;
            candidate = "STU-" + nextNum;
        }
        return candidate;
    }

    private void validateStudentFields(Student student) throws ValidationException {
        if (student == null) {
            throw new ValidationException("Student details cannot be empty.");
        }
        if (student.getStudentId().isEmpty()) {
            throw new ValidationException("Student ID is required.");
        }
        if (student.getName().isEmpty()) {
            throw new ValidationException("Student name is required.");
        }
        if (student.getUsn().isEmpty()) {
            throw new ValidationException("USN / Roll Number is required.");
        }
        if (student.getClassName().isEmpty()) {
            throw new ValidationException("Class / Section is required.");
        }
        if (student.getDepartment().isEmpty()) {
            throw new ValidationException("Department is required.");
        }
        if (student.getSemester() < 1 || student.getSemester() > 12) {
            throw new ValidationException("Semester must be between 1 and 12.");
        }
    }

    private boolean existsStudentIdOrUsn(SQLiteDatabase db, String studentId, String usn, long excludeDbId) {
        String sql = "SELECT 1 FROM " + StudentRankDbHelper.TABLE_STUDENTS
                + " WHERE (" + StudentRankDbHelper.COL_STUDENT_ID + " = ? OR " + StudentRankDbHelper.COL_USN + " = ?) "
                + "AND " + StudentRankDbHelper.COL_ID + " != ? LIMIT 1";
        try (Cursor c = db.rawQuery(sql, new String[]{studentId, usn, String.valueOf(excludeDbId)})) {
            return c.moveToFirst();
        }
    }

    private ContentValues toStudentContentValues(Student s) {
        ContentValues cv = new ContentValues();
        cv.put(StudentRankDbHelper.COL_STUDENT_ID, s.getStudentId());
        cv.put(StudentRankDbHelper.COL_NAME, s.getName());
        cv.put(StudentRankDbHelper.COL_USN, s.getUsn());
        cv.put(StudentRankDbHelper.COL_CLASS_NAME, s.getClassName());
        cv.put(StudentRankDbHelper.COL_DEPARTMENT, s.getDepartment());
        cv.put(StudentRankDbHelper.COL_SEMESTER, s.getSemester());
        return cv;
    }

    private Student readStudent(Cursor c) {
        return new Student(
                c.getLong(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_ID)),
                c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_STUDENT_ID)),
                c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_NAME)),
                c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_USN)),
                c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_CLASS_NAME)),
                c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_DEPARTMENT)),
                c.getInt(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_SEMESTER))
        );
    }

    // ==================== SUBJECTS CRUD ====================

    public long addSubject(Subject subject) throws ValidationException, InvalidMarksException {
        validateSubject(subject);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (existsSubjectCode(db, subject.getCode(), -1L)) {
            throw new ValidationException("Subject code '" + subject.getCode() + "' already exists.");
        }
        ContentValues cv = new ContentValues();
        cv.put(StudentRankDbHelper.COL_SUBJECT_CODE, subject.getCode());
        cv.put(StudentRankDbHelper.COL_SUBJECT_NAME, subject.getName());
        cv.put(StudentRankDbHelper.COL_MAX_MARKS, subject.getMaxMarks());
        cv.put(StudentRankDbHelper.COL_PASS_MARKS, subject.getPassMarks());
        long id = db.insert(StudentRankDbHelper.TABLE_SUBJECTS, null, cv);
        if (id == -1) {
            throw new ValidationException("Failed to add subject.");
        }
        subject.setDbId(id);
        return id;
    }

    public void updateSubject(Subject subject) throws ValidationException, InvalidMarksException {
        validateSubject(subject);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (existsSubjectCode(db, subject.getCode(), subject.getDbId())) {
            throw new ValidationException("Subject code '" + subject.getCode() + "' already exists.");
        }
        int highestRecorded = getHighestMarksForSubject(db, subject.getDbId());
        if (subject.getMaxMarks() < highestRecorded) {
            throw new InvalidMarksException(
                    "Cannot lower Max Marks to " + subject.getMaxMarks()
                            + " because a student already has " + highestRecorded + " marks.");
        }
        ContentValues cv = new ContentValues();
        cv.put(StudentRankDbHelper.COL_SUBJECT_CODE, subject.getCode());
        cv.put(StudentRankDbHelper.COL_SUBJECT_NAME, subject.getName());
        cv.put(StudentRankDbHelper.COL_MAX_MARKS, subject.getMaxMarks());
        cv.put(StudentRankDbHelper.COL_PASS_MARKS, subject.getPassMarks());
        db.update(StudentRankDbHelper.TABLE_SUBJECTS, cv,
                StudentRankDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(subject.getDbId())});
    }

    public void deleteSubject(long subjectDbId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(StudentRankDbHelper.TABLE_SUBJECTS,
                StudentRankDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(subjectDbId)});
    }

    public List<Subject> getAllSubjects() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Subject> list = new ArrayList<>();
        try (Cursor c = db.query(
                StudentRankDbHelper.TABLE_SUBJECTS,
                null, null, null, null, null,
                StudentRankDbHelper.COL_SUBJECT_CODE + " ASC")) {
            while (c.moveToNext()) {
                list.add(new Subject(
                        c.getLong(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_SUBJECT_CODE)),
                        c.getString(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_SUBJECT_NAME)),
                        c.getInt(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_MAX_MARKS)),
                        c.getInt(c.getColumnIndexOrThrow(StudentRankDbHelper.COL_PASS_MARKS))
                ));
            }
        }
        return list;
    }

    private void validateSubject(Subject subject) throws ValidationException, InvalidMarksException {
        if (subject == null) {
            throw new ValidationException("Subject cannot be empty.");
        }
        if (subject.getCode().isEmpty()) {
            throw new ValidationException("Subject code is required.");
        }
        if (subject.getName().isEmpty()) {
            throw new ValidationException("Subject name is required.");
        }
        if (subject.getMaxMarks() <= 0) {
            throw new InvalidMarksException("Maximum marks must be greater than zero.");
        }
        if (subject.getPassMarks() < 0 || subject.getPassMarks() > subject.getMaxMarks()) {
            throw new InvalidMarksException("Passing marks must be between 0 and " + subject.getMaxMarks() + ".");
        }
    }

    private boolean existsSubjectCode(SQLiteDatabase db, String code, long excludeId) {
        String sql = "SELECT 1 FROM " + StudentRankDbHelper.TABLE_SUBJECTS
                + " WHERE " + StudentRankDbHelper.COL_SUBJECT_CODE + " = ? AND "
                + StudentRankDbHelper.COL_ID + " != ? LIMIT 1";
        try (Cursor c = db.rawQuery(sql, new String[]{code, String.valueOf(excludeId)})) {
            return c.moveToFirst();
        }
    }

    private int getHighestMarksForSubject(SQLiteDatabase db, long subjectDbId) {
        String sql = "SELECT IFNULL(MAX(" + StudentRankDbHelper.COL_MARKS_OBTAINED + "), 0) FROM "
                + StudentRankDbHelper.TABLE_MARKS + " WHERE " + StudentRankDbHelper.COL_MARKS_SUBJECT_ID + " = ?";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(subjectDbId)})) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }
        return 0;
    }

    // ==================== MARKS CRUD ====================

    public void saveStudentMarks(long studentDbId, Map<Long, Integer> subjectMarksMap)
            throws ValidationException, InvalidMarksException {
        if (studentDbId <= 0) {
            throw new ValidationException("Please select a valid student.");
        }
        List<Subject> subjects = getAllSubjects();
        if (subjects.isEmpty()) {
            throw new ValidationException("No subjects found. Please add at least one subject first.");
        }

        Map<Long, Subject> subjectById = new HashMap<>();
        for (Subject s : subjects) {
            subjectById.put(s.getDbId(), s);
        }

        MarksCalculator calculator = createMarksCalculator();

        // Validate all submitted marks before opening transaction
        for (Map.Entry<Long, Integer> entry : subjectMarksMap.entrySet()) {
            Subject subject = subjectById.get(entry.getKey());
            if (subject == null) {
                throw new ValidationException("Referenced subject no longer exists.");
            }
            if (entry.getValue() != null) {
                calculator.validateMarks(entry.getValue(), subject.getMaxMarks(), subject.getPassMarks());
            }
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Map.Entry<Long, Integer> entry : subjectMarksMap.entrySet()) {
                long subjectId = entry.getKey();
                Integer score = entry.getValue();
                if (score == null) {
                    db.delete(StudentRankDbHelper.TABLE_MARKS,
                            StudentRankDbHelper.COL_MARKS_STUDENT_ID + " = ? AND "
                                    + StudentRankDbHelper.COL_MARKS_SUBJECT_ID + " = ?",
                            new String[]{String.valueOf(studentDbId), String.valueOf(subjectId)});
                } else {
                    ContentValues cv = new ContentValues();
                    cv.put(StudentRankDbHelper.COL_MARKS_STUDENT_ID, studentDbId);
                    cv.put(StudentRankDbHelper.COL_MARKS_SUBJECT_ID, subjectId);
                    cv.put(StudentRankDbHelper.COL_MARKS_OBTAINED, score);
                    db.insertWithOnConflict(StudentRankDbHelper.TABLE_MARKS, null, cv,
                            SQLiteDatabase.CONFLICT_REPLACE);
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<MarksEntry> getMarksForStudent(long studentDbId) {
        return queryMarks("WHERE m." + StudentRankDbHelper.COL_MARKS_STUDENT_ID + " = ?",
                new String[]{String.valueOf(studentDbId)});
    }

    public List<MarksEntry> getAllMarks() {
        return queryMarks("", null);
    }

    private List<MarksEntry> queryMarks(String whereClause, String[] args) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<MarksEntry> list = new ArrayList<>();
        String sql = "SELECT m." + StudentRankDbHelper.COL_ID + ", "
                + "m." + StudentRankDbHelper.COL_MARKS_STUDENT_ID + ", "
                + "m." + StudentRankDbHelper.COL_MARKS_SUBJECT_ID + ", "
                + "sub." + StudentRankDbHelper.COL_SUBJECT_CODE + ", "
                + "sub." + StudentRankDbHelper.COL_SUBJECT_NAME + ", "
                + "m." + StudentRankDbHelper.COL_MARKS_OBTAINED + ", "
                + "sub." + StudentRankDbHelper.COL_MAX_MARKS + ", "
                + "sub." + StudentRankDbHelper.COL_PASS_MARKS + " "
                + "FROM " + StudentRankDbHelper.TABLE_MARKS + " m "
                + "INNER JOIN " + StudentRankDbHelper.TABLE_SUBJECTS + " sub "
                + "ON m." + StudentRankDbHelper.COL_MARKS_SUBJECT_ID + " = sub." + StudentRankDbHelper.COL_ID + " "
                + whereClause + " "
                + "ORDER BY sub." + StudentRankDbHelper.COL_SUBJECT_CODE + " ASC";

        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(new MarksEntry(
                        c.getLong(0),
                        c.getLong(1),
                        c.getLong(2),
                        c.getString(3),
                        c.getString(4),
                        c.getInt(5),
                        c.getInt(6),
                        c.getInt(7)
                ));
            }
        }
        return list;
    }

    // ==================== PERFORMANCE & ANALYTICS ====================

    public ClassStatistics getClassStatistics() {
        List<Student> students = getAllStudents();
        List<Subject> subjects = getAllSubjects();
        List<MarksEntry> allMarks = getAllMarks();

        Map<Long, List<MarksEntry>> marksByStudent = new HashMap<>();
        for (MarksEntry entry : allMarks) {
            marksByStudent.computeIfAbsent(entry.getStudentDbId(), k -> new ArrayList<>()).add(entry);
        }

        MarksCalculator calculator = createMarksCalculator();
        List<StudentPerformance> performances = new ArrayList<>();
        for (Student s : students) {
            List<MarksEntry> entries = marksByStudent.getOrDefault(s.getDbId(), new ArrayList<>());
            performances.add(calculator.evaluateStudent(s, entries));
        }

        return analyticsService.computeStatistics(performances, subjects, allMarks);
    }

    public StudentPerformance getStudentPerformance(long studentDbId) {
        ClassStatistics stats = getClassStatistics();
        for (StudentPerformance sp : stats.getRankedStudents()) {
            if (sp.getStudent().getDbId() == studentDbId) {
                return sp;
            }
        }
        return null;
    }

    /**
     * Loads realistic sample class records when the database has no students yet,
     * demonstrating tied competition rankings (1, 2, 2, 4), topper, and fail cases.
     */
    public void seedSampleDataIfEmpty() throws ValidationException, DuplicateStudentException, InvalidMarksException {
        if (!getAllStudents().isEmpty() || !getAllSubjects().isEmpty()) {
            return;
        }
        long s1 = addSubject(new Subject("1BAIL306", "OOPs with Java", 100, 40));
        long s2 = addSubject(new Subject("BCS302", "Data Structures", 100, 40));
        long s3 = addSubject(new Subject("BCS303", "DBMS & SQLite", 100, 40));
        long s4 = addSubject(new Subject("BCS304", "Computer Networks", 100, 40));

        long st1 = addStudent(new Student("STU-101", "Meena Nair", "1DS24AI001", "AIML-3A", "AIML", 3));
        long st2 = addStudent(new Student("STU-102", "Arun Kumar", "1DS24AI002", "AIML-3A", "AIML", 3));
        long st3 = addStudent(new Student("STU-103", "Priya Sharma", "1DS24AI003", "AIML-3A", "AIML", 3));
        long st4 = addStudent(new Student("STU-104", "Rahul Verma", "1DS24AI004", "AIML-3A", "AIML", 3));
        long st5 = addStudent(new Student("STU-105", "Kiran Rao", "1DS24AI005", "AIML-3A", "AIML", 3));

        // Meena: 376/400 = 94.00% -> Rank 1 (Topper)
        saveStudentMarks(st1, mapScores(s1, 95, s2, 92, s3, 96, s4, 93));
        // Arun & Priya tied: 352/400 = 88.00% -> Rank 2, 2
        saveStudentMarks(st2, mapScores(s1, 88, s2, 86, s3, 90, s4, 88));
        saveStudentMarks(st3, mapScores(s1, 90, s2, 84, s3, 89, s4, 89));
        // Rahul: 296/400 = 74.00% -> Rank 4 (competition ranking 1, 2, 2, 4)
        saveStudentMarks(st4, mapScores(s1, 76, s2, 72, s3, 78, s4, 70));
        // Kiran: failed BCS302 (32 < 40) -> Rank 5, Fail
        saveStudentMarks(st5, mapScores(s1, 58, s2, 32, s3, 61, s4, 55));
    }

    private Map<Long, Integer> mapScores(long k1, int v1, long k2, int v2,
                                         long k3, int v3, long k4, int v4) {
        Map<Long, Integer> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        return map;
    }
}
