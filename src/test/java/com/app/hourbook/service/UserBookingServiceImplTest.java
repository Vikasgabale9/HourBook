package com.app.hourbook.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.app.hourbook.enums.BookingStatus;
import com.app.hourbook.enums.GroundStatus;
import com.app.hourbook.enums.PaymentStatus;
import com.app.hourbook.model.AppUserDetails;
import com.app.hourbook.model.Booking;
import com.app.hourbook.model.Ground;
import com.app.hourbook.repository.AppUserDetailsRepository;
import com.app.hourbook.repository.BookingRepository;
import com.app.hourbook.repository.GroundRepository;

@ExtendWith(MockitoExtension.class)
class UserBookingServiceImplTest {

    @Mock GroundRepository groundRepository;
    @Mock BookingRepository bookingRepository;
    @Mock AppUserDetailsRepository userRepository;
    @Mock PaymentService paymentService;

    @InjectMocks UserBookingServiceImpl service;

    private AppUserDetails user;
    private Ground ground;

    @BeforeEach
    void setUp() {
        user = new AppUserDetails();
        user.setId(10);

        ground = new Ground();
        ground.setId(20);
        ground.setStatus(GroundStatus.APPROVED);
        ground.setIsActive(true);
        ground.setOpeningTime(LocalTime.of(8, 0));
        ground.setClosingTime(LocalTime.of(22, 0));
        ground.setSlotDurationMinutes(60);
        ground.setPricePerHour(1000.0);
    }

    private Booking pendingBooking() {
        Booking booking = new Booking();
        booking.setId(100);
        booking.setUser(user);
        booking.setGround(ground);
        booking.setBookingDate(LocalDate.now().plusDays(2));
        booking.setStartTime(LocalTime.of(10, 0));
        booking.setEndTime(LocalTime.of(11, 0));
        booking.setTotalAmount(1000.0);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.CREATED);
        booking.setRazorpayOrderId("order_123");
        return booking;
    }

    @Test
    void validPaymentConfirmsBooking() {
        Booking booking = pendingBooking();
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        when(paymentService.verifyPayment("order_123", "pay_123", "sig_valid"))
                .thenReturn(true);

        assertTrue(service.verifyPayment(100, 10, "order_123", "pay_123", "sig_valid"));
        assertEquals(PaymentStatus.PAID, booking.getPaymentStatus());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals("pay_123", booking.getRazorpayPaymentId());
        assertEquals("sig_valid", booking.getRazorpaySignature());
        verify(bookingRepository).save(booking);
    }

    @Test
    void invalidSignatureMarksPendingPaymentFailedAndDoesNotConfirm() {
        Booking booking = pendingBooking();
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        when(paymentService.verifyPayment(anyString(), anyString(), anyString())).thenReturn(false);

        assertFalse(service.verifyPayment(100, 10, "order_123", "pay_bad", "sig_bad"));
        assertEquals(PaymentStatus.FAILED, booking.getPaymentStatus());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    void missingPaymentFieldsAreRejectedBeforeRepositoryAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> service.verifyPayment(100, 10, "order_123", "", "sig"));
        verifyNoInteractions(bookingRepository, paymentService);
    }

    @Test
    void unknownBookingIsRejected() {
        when(bookingRepository.findByIdForUpdate(999)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> service.verifyPayment(999, 10, "order_123", "pay", "sig"));
    }

    @Test
    void paymentByAnotherUserIsRejected() {
        Booking booking = pendingBooking();
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        assertThrows(IllegalArgumentException.class,
                () -> service.verifyPayment(100, 999, "order_123", "pay", "sig"));
        verifyNoInteractions(paymentService);
    }

    @Test
    void wrongRazorpayOrderIsRejected() {
        Booking booking = pendingBooking();
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        assertThrows(IllegalArgumentException.class,
                () -> service.verifyPayment(100, 10, "order_wrong", "pay", "sig"));
        verifyNoInteractions(paymentService);
    }

    @Test
    void webhookFirstThenFrontendSamePaymentIsIdempotent() {
        Booking booking = pendingBooking();
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setRazorpayPaymentId("pay_123");
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        when(paymentService.verifyPayment("order_123", "pay_123", "sig_valid")).thenReturn(true);

        assertTrue(service.verifyPayment(100, 10, "order_123", "pay_123", "sig_valid"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void differentPaymentCannotOverwriteAlreadyPaidPayment() {
        Booking booking = pendingBooking();
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setRazorpayPaymentId("pay_original");
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        when(paymentService.verifyPayment("order_123", "pay_duplicate", "sig_valid")).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> service.verifyPayment(100, 10, "order_123", "pay_duplicate", "sig_valid"));
        assertEquals("pay_original", booking.getRazorpayPaymentId());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void lateValidPaymentCannotReopenExpiredBooking() {
        Booking booking = pendingBooking();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setPaymentStatus(PaymentStatus.EXPIRED);
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        when(paymentService.verifyPayment("order_123", "pay_123", "sig_valid")).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> service.verifyPayment(100, 10, "order_123", "pay_123", "sig_valid"));
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(PaymentStatus.EXPIRED, booking.getPaymentStatus());
    }

    @Test
    void cancellationOfPaidBookingKeepsPaidStatusAndCancelsBooking() {
        Booking booking = pendingBooking();
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentStatus(PaymentStatus.PAID);
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));

        service.cancelBooking(100, 10);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(PaymentStatus.PAID, booking.getPaymentStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    void alreadyCancelledBookingCannotBeCancelledAgain() {
        Booking booking = pendingBooking();
        booking.setStatus(BookingStatus.CANCELLED);
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        assertThrows(IllegalStateException.class, () -> service.cancelBooking(100, 10));
    }

    @Test
    void completedBookingCannotBeCancelled() {
        Booking booking = pendingBooking();
        booking.setStatus(BookingStatus.COMPLETED);
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        assertThrows(IllegalStateException.class, () -> service.cancelBooking(100, 10));
    }

    @Test
    void anotherUserCannotCancelBooking() {
        Booking booking = pendingBooking();
        when(bookingRepository.findByIdForUpdate(100)).thenReturn(Optional.of(booking));
        assertThrows(IllegalArgumentException.class, () -> service.cancelBooking(100, 999));
    }

    @Test
    void bookingCreationRejectsOverlappingSlot() {
        when(groundRepository.findByIdForUpdate(20)).thenReturn(Optional.of(ground));
        when(userRepository.findById(10)).thenReturn(Optional.of(user));
        when(bookingRepository.existsOverlappingBooking(eq(20), any(), eq(LocalTime.of(10, 0)),
                eq(LocalTime.of(11, 0)), anyList())).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.createBooking(10, 20, LocalDate.now().plusDays(2), LocalTime.of(10, 0)));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookingCreationRejectsUnapprovedGround() {
        ground.setStatus(GroundStatus.PENDING);
        when(groundRepository.findByIdForUpdate(20)).thenReturn(Optional.of(ground));
        assertThrows(IllegalStateException.class,
                () -> service.createBooking(10, 20, LocalDate.now().plusDays(2), LocalTime.of(10, 0)));
        verifyNoInteractions(userRepository);
    }

    @Test
    void bookingCreationRejectsMisalignedSlot() {
        when(groundRepository.findByIdForUpdate(20)).thenReturn(Optional.of(ground));
        when(userRepository.findById(10)).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class,
                () -> service.createBooking(10, 20, LocalDate.now().plusDays(2), LocalTime.of(10, 30)));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookingCreationSavesPendingBookingWithCalculatedPrice() {
        when(groundRepository.findByIdForUpdate(20)).thenReturn(Optional.of(ground));
        when(userRepository.findById(10)).thenReturn(Optional.of(user));
        when(bookingRepository.existsOverlappingBooking(anyInt(), any(), any(), any(), anyList()))
                .thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking result = service.createBooking(10, 20, LocalDate.now().plusDays(2), LocalTime.of(10, 0));

        assertEquals(BookingStatus.PENDING, result.getStatus());
        assertEquals(PaymentStatus.CREATED, result.getPaymentStatus());
        assertEquals(LocalTime.of(11, 0), result.getEndTime());
        assertEquals(1000.0, result.getTotalAmount());
    }
}
