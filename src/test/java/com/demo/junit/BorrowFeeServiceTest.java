package com.demo.junit;

import com.demo.service.BorrowFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class BorrowFeeServiceTest {

    private BorrowFeeService feeService;

    @BeforeEach
    void setUp() {
        feeService = new BorrowFeeService();
    }

    @ParameterizedTest
    @CsvSource({
            "0, 5",
            "1000001, 5",
            "10000, 0",
            "10000, 366"
    })
    @DisplayName("TC_JU_11: Tinh phi nem ngoai le khi dau vao ngoai bien")
    void testCalculateFeeInvalidInput(double dailyRate, int days) {
        assertThrows(IllegalArgumentException.class,
                () -> feeService.calculateFee(dailyRate, days, ""));
    }

    @ParameterizedTest
    @CsvSource({
            "10000, 6, 60000",
            "10000, 7, 66500",
            "10000, 14, 126000",
            "10000, 30, 255000"
    })
    @DisplayName("TC_JU_12: Giam gia theo thoi luong muon 0%, 5%, 10%, 15%")
    void testDurationDiscount(double dailyRate, int days, double expected) {
        assertEquals(expected, feeService.calculateFee(dailyRate, days, ""), 0.01);
    }

    @Test
    @DisplayName("TC_JU_13: Ap ma STUDENT10 (tran 30k), VIP20 (tran 80k) va ma sai")
    void testMemberCodes() {
        assertEquals(470_000, feeService.calculateFee(100_000, 5, "STUDENT10"), 0.01);
        assertEquals(420_000, feeService.calculateFee(100_000, 5, "VIP20"), 0.01);
        assertThrows(IllegalArgumentException.class,
                () -> feeService.calculateFee(10_000, 5, "INVALID"));
    }

    @Test
    @DisplayName("TC_JU_14: Kiem tra bien afterDuration >= 100000 cho ma STUDENT10 (BR-FEE-03)")
    void testStudentCodeBoundaryOnAfterDuration() {
        // subtotal = 10.000 * 10 = 100.000 -> giam 5% con afterDuration = 95.000 < 100.000
        // Theo BR-FEE-03: khong du dieu kien ap ma STUDENT10 -> ket qua phai la 95.000
        double actual = feeService.calculateFee(10_000, 10, "STUDENT10");
        assertEquals(95_000, actual, 0.01,
                "Theo BR-FEE-03, dieu kien >= 100.000 tinh tren afterDuration (95.000 < 100.000)");
    }
}
