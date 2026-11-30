package io.cyborgcode.roa.ui.storage;

import io.cyborgcode.roa.framework.storage.DataExtractor;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataExtractorsUiTest {

   private enum Key { ACCOUNTS }

   @Test
   void readsTheLatestMatchingResponseBodyWithJsonPath() {
      List<ApiResponse> responses = List.of(
            response("/accounts/one", "{\"id\":1}"),
            response("/other", "{\"id\":9}"),
            response("/accounts/two", "{\"id\":2}"));
      DataExtractor<Integer> extractor = DataExtractorsUi.responseBodyExtraction("/accounts", "$.id");

      assertEquals(2, extractor.extract(responses));
      assertEquals(1, DataExtractorsUi.<Integer>responseBodyExtraction("/accounts", "$.id", 2)
            .extract(responses));
   }

   @Test
   void rejectsAnUnavailableResponseIndex() {
      List<ApiResponse> responses = List.of(response("/accounts/one", "{\"id\":1}"));

      DataExtractor<Object> invalidZeroIndex = DataExtractorsUi.responseBodyExtraction("/accounts", "$.id", 0);
      DataExtractor<Object> invalidSecondIndex = DataExtractorsUi.responseBodyExtraction("/accounts", "$.id", 2);
      assertThrows(IllegalArgumentException.class, () -> invalidZeroIndex.extract(responses));
      assertThrows(IllegalArgumentException.class, () -> invalidSecondIndex.extract(responses));
   }

   @Test
   void findsTableRowsByNormalizedCellText() {
      Row first = new Row(" Alice ", "Savings");
      Row second = new Row("Bob", "Current");
      DataExtractor<Row> extractor = DataExtractorsUi.tableRowExtractor(Key.ACCOUNTS, "alice", "SAVINGS");

      assertSame(first, extractor.extract(List.of(first, second)));
      assertNull(DataExtractorsUi.tableRowExtractor(Key.ACCOUNTS, "Cara").extract(List.of(first, second)));
   }

   @Test
   void extractsRowsByIndexFromListsAndSingleValues() {
      Row first = new Row("Alice", "Savings");
      Row second = new Row("Bob", "Current");

      assertSame(second, DataExtractorsUi.<Row>tableRowExtractor(Key.ACCOUNTS, 1)
            .extract(List.of(first, second)));
      assertSame(first, DataExtractorsUi.<Row>tableRowExtractor(Key.ACCOUNTS, 0).extract(first));
      DataExtractor<Row> unavailableRow = DataExtractorsUi.tableRowExtractor(Key.ACCOUNTS, 2);
      List<Row> rows = List.of(first, second);
      assertThrows(IndexOutOfBoundsException.class, () -> unavailableRow.extract(rows));
   }

   private static ApiResponse response(String url, String body) {
      ApiResponse response = new ApiResponse(url, "GET", 200);
      response.setBody(body);
      return response;
   }

   private static class Row {
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private final TableCell<?> name;
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private final TableCell<?> account;
      private Row(String name, String account) {
         this.name = new TableCell<>(name);
         this.account = new TableCell<>(account);
      }
   }
}
