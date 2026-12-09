package io.temporal.samples.getresultsasync;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowStub;
import java.util.concurrent.CompletableFuture;

public class Starter {

  /**
   * Show the use and difference between getResult and getResultAsync for waiting on workflow
   * results.
   */
  public static void main(String[] args) {
    MyWorkflow workflowStub1 =
        Worker.client.newWorkflowStub(
            MyWorkflow.class,
            WorkflowOptions.newBuilder().setTaskQueue(Worker.TASK_QUEUE_NAME).build());

    MyWorkflow workflowStub2 =
        Worker.client.newWorkflowStub(
            MyWorkflow.class,
            WorkflowOptions.newBuilder().setTaskQueue(Worker.TASK_QUEUE_NAME).build());

    // Start workflow async (not blocking thread)
    WorkflowClient.start(workflowStub1::justSleep, 3);
    WorkflowStub untypedStub1 = WorkflowStub.fromTyped(workflowStub1);

    // Get the results, waiting for workflow to complete
    String result1 = untypedStub1.getResult(String.class); // blocking call, waiting to complete
    System.out.println("Result1: " + result1);

    // Start the workflow again (async)
    WorkflowClient.start(workflowStub2::justSleep, 5);
    WorkflowStub untypedStub2 = WorkflowStub.fromTyped(workflowStub2);

    // getResultAsync returns a CompletableFuture
    // It is not a blocking call like getResult(...)
    printAsyncResult(untypedStub2.getResultAsync(String.class));
    System.out.println("Done waiting on result2...");
    System.exit(0);
  }

  static void printAsyncResult(CompletableFuture<String> result) {
    CompletableFuture<Void> printedResult =
        result.thenAccept(result2 -> System.out.println("Result2: " + result2));

    System.out.println("Waiting on result2...");
    printedResult.join();
  }
}
