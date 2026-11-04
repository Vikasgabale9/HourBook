package com.app.hourbook.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.app.hourbook.enums.BookingStatus;
import com.app.hourbook.enums.PaymentStatus;
import com.app.hourbook.model.Booking;
import com.app.hourbook.model.WebhookEvent;
import com.app.hourbook.repository.BookingRepository;
import com.app.hourbook.repository.WebhookEventRepository;

@ExtendWith(MockitoExtension.class)
class RazorpayWebhookServiceTest {

    @Mock BookingRepository bookingRepository;
    @Mock WebhookEventRepository webhookEventRepository;
    @InjectMocks RazorpayWebhookService service;

    private Booking booking;
    private WebhookEvent webhookEvent;

    @BeforeEach
    void setUp() {
        booking = new Booking();
        booking.setId(101);
        booking.setRazorpayOrderId("order_123");
        booking.setTotalAmount(1000.0);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.CREATED);

        webhookEvent = new WebhookEvent();
        webhookEvent.setEventId("evt_123");
        webhookEvent.setEventType("payment.captured");
    }

    private String payload(String event, String orderId, String paymentId,
                           String status, long amount, String currency) {
        return """
            {
              "event":"%s",
              "payload":{
                "payment":{
                  "entity":{
                    "id":"%s",
                    "order_id":"%s",
                    "status":"%s",
                    "amount":%d,
                    "currency":"%s"
                  }
                }
              }
            }
            """.formatted(event, paymentId, orderId, status, amount, currency);
    }

    private void prepareNewEvent() {
        when(webhookEventRepository.insertIfAbsent("evt_123", "payment.captured"))
                .thenReturn(1);
        when(webhookEventRepository.findByEventId("evt_123"))
                .thenReturn(Optional.of(webhookEvent));
        when(bookingRepository.findByRazorpayOrderId("order_123"))
                .thenReturn(Optional.of(booking));
    }

    @Test
    void capturedPaymentConfirmsPendingBooking() {
        prepareNewEvent();
        service.processEvent(payload("payment.captured", "order_123", "pay_123", "captured", 100000, "INR"), "evt_123");

        assertEquals(PaymentStatus.PAID, booking.getPaymentStatus());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals("pay_123", booking.getRazorpayPaymentId());
        assertEquals("PROCESSED", webhookEvent.getStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    void duplicateEventIsIgnoredWithoutBookingLookup() {
        when(webhookEventRepository.insertIfAbsent("evt_123", "payment.captured"))
                .thenReturn(0);

        service.processEvent(payload("payment.captured", "order_123", "pay_123", "captured", 100000, "INR"), "evt_123");

        verifyNoInteractions(bookingRepository);
        verify(webhookEventRepository, never()).findByEventId(anyString());
    }

    @Test
    void paymentAmountMismatchRequiresReviewAndDoesNotConfirm() {
        prepareNewEvent();
        service.processEvent(payload("payment.captured", "order_123", "pay_123", "captured", 99999, "INR"), "evt_123");

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertEquals(PaymentStatus.CREATED, booking.getPaymentStatus());
        assertEquals("REVIEW_REQUIRED", webhookEvent.getStatus());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void nonInrPaymentRequiresReview() {
        prepareNewEvent();
        service.processEvent(payload("payment.captured", "order_123", "pay_123", "captured", 100000, "USD"), "evt_123");
        assertEquals("REVIEW_REQUIRED", webhookEvent.getStatus());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }

    @Test
    void wrongOrderIdDoesNotUpdateBooking() {
        when(webhookEventRepository.insertIfAbsent(
                "evt_123", "payment.captured"
        )).thenReturn(1);

        when(webhookEventRepository.findByEventId("evt_123"))
                .thenReturn(Optional.of(webhookEvent));

        when(bookingRepository.findByRazorpayOrderId("order_wrong"))
                .thenReturn(Optional.empty());

        service.processEvent(
                payload("payment.captured", "order_wrong",
                        "pay_123", "captured", 100000, "INR"),
                "evt_123"
        );

        assertEquals("IGNORED", webhookEvent.getStatus());

        verify(bookingRepository)
                .findByRazorpayOrderId("order_wrong");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void failedPaymentLeavesBookingPendingAndMarksPaymentFailed() {
        webhookEvent.setEventType("payment.failed");
        when(webhookEventRepository.insertIfAbsent("evt_123", "payment.failed")).thenReturn(1);
        when(webhookEventRepository.findByEventId("evt_123")).thenReturn(Optional.of(webhookEvent));
        when(bookingRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.of(booking));

        service.processEvent(payload("payment.failed", "order_123", "pay_failed", "failed", 100000, "INR"), "evt_123");

        assertEquals(PaymentStatus.FAILED, booking.getPaymentStatus());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertNull(booking.getRazorpayPaymentId());
        assertEquals("PROCESSED", webhookEvent.getStatus());
    }

    @Test
    void lateCapturedPaymentDoesNotReopenExpiredBooking() {
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setPaymentStatus(PaymentStatus.EXPIRED);
        prepareNewEvent();

        service.processEvent(payload("payment.captured", "order_123", "pay_late", "captured", 100000, "INR"), "evt_123");

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(PaymentStatus.PAID, booking.getPaymentStatus());
        assertEquals("pay_late", booking.getRazorpayPaymentId());
        assertEquals("REVIEW_REQUIRED", webhookEvent.getStatus());
    }

    @Test
    void secondDifferentCapturedPaymentDoesNotOverwriteOriginalPaymentId() {
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setRazorpayPaymentId("pay_original");
        prepareNewEvent();

        service.processEvent(payload("payment.captured", "order_123", "pay_duplicate", "captured", 100000, "INR"), "evt_123");

        assertEquals("pay_original", booking.getRazorpayPaymentId());
        assertEquals("REVIEW_REQUIRED", webhookEvent.getStatus());
    }

    @Test
    void sameCapturedPaymentAgainIsProcessedWithoutOverwriting() {
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setRazorpayPaymentId("pay_123");
        prepareNewEvent();

        service.processEvent(payload("payment.captured", "order_123", "pay_123", "captured", 100000, "INR"), "evt_123");

        assertEquals("pay_123", booking.getRazorpayPaymentId());
        assertEquals("PROCESSED", webhookEvent.getStatus());
    }

    @Test
    void failureWebhookCannotDowngradeAlreadyPaidBooking() {
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setRazorpayPaymentId("pay_success");
        webhookEvent.setEventType("payment.failed");
        when(webhookEventRepository.insertIfAbsent("evt_123", "payment.failed")).thenReturn(1);
        when(webhookEventRepository.findByEventId("evt_123")).thenReturn(Optional.of(webhookEvent));
        when(bookingRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.of(booking));

        service.processEvent(payload("payment.failed", "order_123", "pay_failed", "failed", 100000, "INR"), "evt_123");

        assertEquals(PaymentStatus.PAID, booking.getPaymentStatus());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals("pay_success", booking.getRazorpayPaymentId());
    }

    @Test
    void missingOrderIdIsIgnored() {
        when(webhookEventRepository.insertIfAbsent(
                "evt_123", "payment.captured"
        )).thenReturn(1);

        when(webhookEventRepository.findByEventId("evt_123"))
                .thenReturn(Optional.of(webhookEvent));

        String raw = """
        {
          "event": "payment.captured",
          "payload": {
            "payment": {
              "entity": {
                "id": "pay_123",
                "status": "captured",
                "amount": 100000,
                "currency": "INR"
              }
            }
          }
        }
        """;

        service.processEvent(raw, "evt_123");

        assertEquals("IGNORED", webhookEvent.getStatus());
        verifyNoInteractions(bookingRepository);
    }

    @Test
    void unknownRazorpayOrderIsIgnored() {
        when(webhookEventRepository.insertIfAbsent("evt_123", "payment.captured")).thenReturn(1);
        when(webhookEventRepository.findByEventId("evt_123")).thenReturn(Optional.of(webhookEvent));
        when(bookingRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.empty());

        service.processEvent(payload("payment.captured", "order_123", "pay_123", "captured", 100000, "INR"), "evt_123");
        assertEquals("IGNORED", webhookEvent.getStatus());
    }

    @Test
    void authorizedPaymentDoesNotConfirmBooking() {
        webhookEvent.setEventType("payment.authorized");
        when(webhookEventRepository.insertIfAbsent("evt_123", "payment.authorized")).thenReturn(1);
        when(webhookEventRepository.findByEventId("evt_123")).thenReturn(Optional.of(webhookEvent));
        when(bookingRepository.findByRazorpayOrderId("order_123")).thenReturn(Optional.of(booking));

        service.processEvent(payload("payment.authorized", "order_123", "pay_123", "authorized", 100000, "INR"), "evt_123");

        assertEquals(PaymentStatus.PENDING, booking.getPaymentStatus());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertEquals("PROCESSED", webhookEvent.getStatus());
    }
}
