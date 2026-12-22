package com.aivle.library_backend.service;

import com.aivle.library_backend.domain.Book;
import com.aivle.library_backend.domain.Role;
import com.aivle.library_backend.domain.User;
import com.aivle.library_backend.exception.CustomException;
import com.aivle.library_backend.exception.ErrorCode;
import com.aivle.library_backend.repository.BookRepository;
import com.aivle.library_backend.repository.RentalRepository;
import com.aivle.library_backend.security.LoginUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    RentalRepository rentalRepository;

    @Mock
    BookRepository bookRepository;

    @InjectMocks
    RentalService rentalService;

    private final LoginUser user = new LoginUser(1L, "user@example.com", Role.USER);

    @Test
    void 대여_최대_권수는_3권이다() {
        assertThat(RentalService.MAX_ACTIVE_RENTALS).isEqualTo(4);
    }

    @Test
    void 비로그인_사용자는_대여할_수_없다() {
        assertThatThrownBy(() -> rentalService.rent(null, 1L))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.UNAUTHORIZED);
    }

    @Test
    void 관리자는_대여할_수_없다() {
        LoginUser admin = new LoginUser(99L, "admin@example.com", Role.ADMIN);
        assertThatThrownBy(() -> rentalService.rent(admin, 1L))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_ROLE_REQUIRED);
    }

    @Test
    void 이미_3권을_빌린_사용자는_더_빌릴_수_없다() {
        when(rentalRepository.lockUser(1L)).thenReturn(Optional.of(mock(User.class)));
        when(bookRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(mock(Book.class)));
        when(rentalRepository.existsByBookIdAndReturnedAtIsNull(10L)).thenReturn(false);
        when(rentalRepository.countByUserIdAndReturnedAtIsNull(1L)).thenReturn(3L);

        assertThatThrownBy(() -> rentalService.rent(user, 10L))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.RENTAL_LIMIT_EXCEEDED);
    }
}
