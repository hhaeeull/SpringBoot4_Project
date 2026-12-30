package com.inspirecamp7.myspringbootproject4.repository;

import com.inspirecamp7.myspringbootproject4.entity.Customer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * H2 메모리 DB(test 프로파일)로 실행한다.
 * 테스트마다 B001 고객을 등록하고, 끝나면 롤백하므로 실행 순서에 영향을 받지 않는다.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CustomerRepositoryTest {
    @Autowired
    CustomerRepository customerRepository;
    @Autowired
    EntityManager entityManager;

    @BeforeEach
    void setUp() {
        customerRepository.save(newCustomer("B001", "스프링B"));
    }

    private static Customer newCustomer(String customerId, String customerName) {
        Customer customer = new Customer();
        customer.setCustomerId(customerId);
        customer.setCustomerName(customerName);
        return customer;
    }

    @Test
    void testInsert() {
        Customer addedCustomer = customerRepository.save(newCustomer("AB001", "스프링AB"));

        assertThat(addedCustomer.getId()).isNotNull();
        assertThat(addedCustomer.getCustomerId()).isEqualTo("AB001");
        assertThat(addedCustomer.getCustomerName()).isEqualTo("스프링AB");
    }

    //save()를 호출하지 않아도 변경 감지(Dirty Checking)로 update 쿼리가 실행된다
    @Test
    void testUpdateByDirtyChecking() {
        Customer customer = customerRepository.findByCustomerId("B001").orElseThrow();
        customer.setCustomerName("SpringABC");
        entityManager.flush();
        entityManager.clear();

        assertThat(customerRepository.findByCustomerId("B001").orElseThrow().getCustomerName())
                .isEqualTo("SpringABC");
    }

    @Test
    void testRead() {
        assertThat(customerRepository.findByCustomerId("B001"))
                .hasValueSatisfying(customer ->
                        assertThat(customer.getCustomerName()).isEqualTo("스프링B"));
    }

    @Test
    void testFindByNameContains() {
        assertThat(customerRepository.findByCustomerNameContains("스프링"))
                .extracting(Customer::getCustomerId)
                .containsExactly("B001");
    }

    @Test
    void testReadNotFound() {
        Customer notExistCustomer = customerRepository.findByCustomerId("F001")
                .orElseGet(Customer::new);

        assertThat(notExistCustomer.getCustomerId()).isNull();
    }

    @Test
    void testReadNotFoundException() {
        assertThatThrownBy(() -> customerRepository.findByCustomerId("F001")
                .orElseThrow(() -> new RuntimeException("Customer Not Found")))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Customer Not Found");
    }
}
