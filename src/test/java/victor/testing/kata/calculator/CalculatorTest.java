package victor.testing.kata.calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CalculatorTest {

   @Test
   public void shouldReturnZeroForEmptyString() {
       assertThat(Calculator.add("")).isEqualTo(0);
   }

   @Test
   public void shouldReturnSameNumberForSingleNumber() {
       assertThat(Calculator.add("1")).isEqualTo(1);
   }

    @Test
    public void shouldReturnSumOfTwoNumbersSeparatedByComma() {
        assertThat(Calculator.add("1,2")).isEqualTo(3);
    }

    @Test
    public void shouldReturnSumOfNumbersSeparatedByComma() {
        assertThat(Calculator.add("1,2,3,4,5")).isEqualTo(15);
    }

    @Test
    public void shouldReturnSumOfNumbersSeparatedByNewLine() {
        assertThat(Calculator.add("1\n2\n3\n4\n5")).isEqualTo(15);
    }

    @Test
    public void shouldReturnSumOfNumbersSeparatedByNewLineAndComma() {
        assertThat(Calculator.add("1,2\n3\n4,5")).isEqualTo(15);
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingNegativeNumbers() {
       IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> Calculator.add("1,-2"));
       assertThat(exception.getMessage()).isEqualTo("Negatives not allowed: -2");
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingNegativeNumbersAndListAllNegativeNumbersInMessage() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> Calculator.add("1,-2,3,-4,5,-6"));
        assertThat(exception.getMessage()).isEqualTo("Negatives not allowed: -2,-4,-6");
    }

    @Test
    public void shouldIgnoreNumbersGreaterThanThousandAndReturnRemainingSum() {
       assertThat(Calculator.add("1001,2,3,2006,5")).isEqualTo(10);
    }

    @Test
    public void shouldHandleDifferentDelimiterWhenPlacedOnFirstLine() {
       assertThat(Calculator.add("//;\n3;4;9")).isEqualTo(16);
    }


}
