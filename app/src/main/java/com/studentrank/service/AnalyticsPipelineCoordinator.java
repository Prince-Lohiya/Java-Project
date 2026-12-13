package com.studentrank.service;

import com.studentrank.model.StudentPerformance;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates a three-thread analytics processing pipeline using synchronized monitor
 * methods and wait()/notifyAll() inter-thread signaling.
 *
 * Demonstrates Lab 8 (Multithreaded Application with Three Threads):
 * - Thread 1 (RecordDispatcherWorker): feeds evaluated StudentPerformance items into SharedPerformanceBuffer
 * - Thread 2 (HonorsAndPassWorker): wakes up on passing records and aggregates honors/passing metrics
 * - Thread 3 (AtRiskAlertWorker): wakes up on failing/unevaluated records and generates academic alerts
 */
public class AnalyticsPipelineCoordinator {

    public static class PipelineSummary {
        private final int processedPassCount;
        private final int distinctionCount;
        private final int processedAlertCount;
        private final List<String> alerts;

        public PipelineSummary(int processedPassCount, int distinctionCount,
                               int processedAlertCount, List<String> alerts) {
            this.processedPassCount = processedPassCount;
            this.distinctionCount = distinctionCount;
            this.processedAlertCount = processedAlertCount;
            this.alerts = alerts;
        }

        public int getProcessedPassCount() {
            return processedPassCount;
        }

        public int getDistinctionCount() {
            return distinctionCount;
        }

        public int getProcessedAlertCount() {
            return processedAlertCount;
        }

        public List<String> getAlerts() {
            return alerts;
        }
    }

    /**
     * Shared synchronized monitor object coordinating the three threads.
     */
    static class SharedPerformanceBuffer {
        private StudentPerformance currentItem;
        private boolean itemAvailable = false;
        private boolean finished = false;

        public synchronized void publish(StudentPerformance item) throws InterruptedException {
            while (itemAvailable) {
                wait();
            }
            this.currentItem = item;
            this.itemAvailable = true;
            notifyAll();
        }

        public synchronized void markFinished() throws InterruptedException {
            while (itemAvailable) {
                wait();
            }
            this.finished = true;
            notifyAll();
        }

        public synchronized StudentPerformance takePassingStudent() throws InterruptedException {
            while (!finished && (!itemAvailable || !currentItem.isPassed())) {
                wait();
            }
            if (finished) {
                return null;
            }
            StudentPerformance taken = currentItem;
            itemAvailable = false;
            notifyAll();
            return taken;
        }

        public synchronized StudentPerformance takeAlertStudent() throws InterruptedException {
            while (!finished && (!itemAvailable || currentItem.isPassed())) {
                wait();
            }
            if (finished) {
                return null;
            }
            StudentPerformance taken = currentItem;
            itemAvailable = false;
            notifyAll();
            return taken;
        }
    }

    /**
     * Runs the three-thread pipeline over the given student performance list
     * and returns the aggregated summary once all three threads complete.
     */
    public PipelineSummary process(List<StudentPerformance> performances) throws InterruptedException {
        List<StudentPerformance> safeList = performances != null ? performances : new ArrayList<>();
        SharedPerformanceBuffer buffer = new SharedPerformanceBuffer();

        final int[] passCounter = {0};
        final int[] distinctionCounter = {0};
        final int[] alertCounter = {0};
        final List<String> alertMessages = new ArrayList<>();

        Runnable dispatcherJob = () -> {
            try {
                for (StudentPerformance sp : safeList) {
                    buffer.publish(sp);
                }
                buffer.markFinished();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable passWorkerJob = () -> {
            try {
                while (true) {
                    StudentPerformance sp = buffer.takePassingStudent();
                    if (sp == null) {
                        break;
                    }
                    passCounter[0]++;
                    if (sp.getPercentage() >= 75.0) {
                        distinctionCounter[0]++;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable alertWorkerJob = () -> {
            try {
                while (true) {
                    StudentPerformance sp = buffer.takeAlertStudent();
                    if (sp == null) {
                        break;
                    }
                    alertCounter[0]++;
                    if (!sp.hasMarks()) {
                        alertMessages.add(sp.getStudent().getName() + " (" + sp.getStudent().getUsn() + "): No marks entered yet");
                    } else {
                        alertMessages.add(sp.getStudent().getName() + " (" + sp.getStudent().getUsn() + "): Failed "
                                + sp.getFailedSubjectsCount() + " subject(s) - "
                                + String.format("%.1f%%", sp.getPercentage()));
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread t1 = new Thread(dispatcherJob, "SR-Dispatcher");
        Thread t2 = new Thread(passWorkerJob, "SR-PassWorker");
        Thread t3 = new Thread(alertWorkerJob, "SR-AlertWorker");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        return new PipelineSummary(passCounter[0], distinctionCounter[0], alertCounter[0], alertMessages);
    }
}
