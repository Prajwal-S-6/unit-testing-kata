package victor.testing.kata.nuclear;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class})
public class NuclearServiceTest {

   @InjectMocks
   private NuclearService nuclearService;

   @Mock
   private DistanceService distanceService;

   @Mock
   private ProbeService probeService;

   ByteArrayOutputStream byteArrayOutputStream;
   PrintStream originalSystemOut;

   @BeforeEach
   void setUp() {
      byteArrayOutputStream = new ByteArrayOutputStream();
      originalSystemOut = System.out;
      System.setOut(new PrintStream(byteArrayOutputStream));
   }

   @Test
   public void aFirstNaiveTest() {
      IllegalStateException illegalStateException = assertThrows(IllegalStateException.class, () -> nuclearService.interpolateQuantum(0,0));
      assertThat(illegalStateException.getMessage()).isEqualTo("Too few atoms");
   }

   @Test
   public void shouldInterpolateQuantumWhenNumberOfAtomsAreGreaterThanTwicePhaserThreshold(){
      double numOfAtoms = nuclearService.interpolateQuantum(6, 4);
      System.setOut(originalSystemOut);

      String outputMessage = byteArrayOutputStream.toString();

      assertThat(numOfAtoms).isEqualTo(38);
      assertThat(outputMessage).isEqualToIgnoringNewLines("Processing mass 6");
   }

   @Test
   public void shouldInterpolateQuantumWhenNumberOfAtomsAreLessThanOrEqualToTwicePhaserThreshold(){
      nuclearService.phaserThreshold = 7;
      double numOfAtoms = nuclearService.interpolateQuantum(13, 4);

      System.setOut(originalSystemOut);
      String outputMessage = byteArrayOutputStream.toString();

      assertThat(numOfAtoms).isEqualTo(68);
      assertThat(outputMessage).isEqualToIgnoringNewLines("Processing mass 13");
   }

   @Test
   public void shouldReturnTrueWhenDistanceBySpeedIsMoreThanQuanta() {
      when(distanceService.distanceTo(6)).thenReturn(6000L);

      boolean result = nuclearService.hasRequiredMass(12, 3, 6);
      assertTrue(result);
      verify(distanceService, times(1)).distanceTo(6);
   }

   @Test
   public void shouldReturnFalseWhenDistanceBySpeedIsMoreThanQuanta() {
      when(distanceService.distanceTo(6)).thenReturn(6000L);

      boolean result = nuclearService.hasRequiredMass(6000, 3, 6);
      assertFalse(result);
      verify(distanceService, times(1)).distanceTo(6);
   }



   @Test
   public void shouldPrintIgnoringDuplicateStats() {
      Coords coords = new Coords(2,3,4,6);
      when(probeService.hasStatsNear(coords)).thenReturn(true);

      nuclearService.reportProbeStats(coords, 9.8);

      System.setOut(originalSystemOut);
      String output = byteArrayOutputStream.toString();
      assertThat(output).isEqualToIgnoringNewLines("Ignoring duplicate stats at: "+ coords);
      verify(probeService, times(1)).hasStatsNear(coords);
      verify(probeService, never()).reportStats(any(), anyDouble(), any());
   }

   @Test
   public void shouldCallReportStatsUsingCoordsWithNewT() {
      ArgumentCaptor<Coords> argumentCaptor = ArgumentCaptor.forClass(Coords.class);
      Coords coords = new Coords(2,3,4,6);
      LocalDateTime parsedDateTime = LocalDateTime.parse("2025-09-22T17:50:01");
      LocalDateTime currentTime;
      when(probeService.hasStatsNear(coords)).thenReturn(false);
      try(MockedStatic<LocalDateTime> localDateTime = mockStatic(LocalDateTime.class)) {
         localDateTime.when(LocalDateTime::now).thenReturn(parsedDateTime);
         currentTime = LocalDateTime.now();
         nuclearService.reportProbeStats(coords, 9.8);
      }
      verify(probeService, times(1)).reportStats(argumentCaptor.capture(), eq(9.8), eq(currentTime));
      assertThat(argumentCaptor.getValue().getT()).isEqualTo(12);
      assertThat(argumentCaptor.getValue().getX()).isEqualTo(2);
      assertThat(argumentCaptor.getValue().getY()).isEqualTo(3);
      assertThat(argumentCaptor.getValue().getZ()).isEqualTo(4);
   }





}
