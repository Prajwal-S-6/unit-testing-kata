package victor.testing.kata.trip;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

   @InjectMocks
   private TripService tripService;

   @Mock
   private TripRepository tripRepository;

   User user;

   @BeforeEach
   public void setUp() {
      user = new User();
   }

   @Test
   void shouldThrowUserNotLoggedInExceptionWhenCalledCalledGetTripsByUserWithNullUser() {
      assertThrows(UserNotLoggedInException.class, () -> tripService.getTripsByUser(user, null));
   }

   @Test
   void shouldReturnEmptyListWhenUserFriendListIsEmpty() throws UserNotLoggedInException {
      User loggedUser = new User();

      assertThat(tripService.getTripsByUser(user, loggedUser)).isEmpty();
      verify(tripRepository, never()).findTripsByUser(any());
   }

   @Test
   void shouldReturnEmptyListWhenLoggedUserIsNotInUserFriendsList() throws UserNotLoggedInException {
      user.addFriend(new User());
      User loggedUser = new User();

      assertThat(tripService.getTripsByUser(user, loggedUser)).isEmpty();
      verify(tripRepository, never()).findTripsByUser(any());
   }

   @Test
   void shouldGetTripListOfUserWhenLoggedInUserIsInFriendList() throws UserNotLoggedInException {

      User loggedInUser = new User();
      user.addFriend(loggedInUser);
      when(tripRepository.findTripsByUser(user)).thenReturn(Arrays.asList(new Trip(), new Trip()));

      List<Trip> tripList = tripService.getTripsByUser(user, loggedInUser);
      assertThat(tripList.size()).isEqualTo(2);
      verify(tripRepository, times(1)).findTripsByUser(user);
   }



}