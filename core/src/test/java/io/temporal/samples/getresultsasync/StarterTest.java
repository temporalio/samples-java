package io.temporal.samples.getresultsasync;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import org.junit.Test;

public class StarterTest {

  @Test
  public void propagatesAsyncFailure() {
    IllegalStateException failure = new IllegalStateException("workflow failed");

    CompletionException thrown =
        assertThrows(
            CompletionException.class,
            () -> Starter.printAsyncResult(CompletableFuture.failedFuture(failure)));

    assertSame(failure, thrown.getCause());
  }

  @Test
  public void waitsForTheResultPrintingStage() {
    CompletableFuture<String> result =
        new CompletableFuture<String>() {
          @Override
          public <U> CompletableFuture<U> newIncompleteFuture() {
            return new CompletableFuture<U>() {
              @Override
              public U join() {
                completeResult();
                return super.join();
              }
            };
          }

          private void completeResult() {
            complete("workflow result");
          }
        };

    Starter.printAsyncResult(result);

    assertTrue("The pending result should complete during the wait", result.isDone());
  }
}
