package io.carrie.employee.employee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.carrie.employee.contract.Contract;
import io.carrie.employee.employee.enums.EmployeeStatus;

// Covers Employee.getStatus() for each status it can return (issue #55)
public class EmployeeStatusTest {

        private static final LocalDate TODAY = LocalDate.now();

        private static Contract contract(LocalDate startDate, LocalDate endDate) {
                return Contract.builder().startDate(startDate).endDate(endDate).build();
        }

        private static Employee employeeWith(Contract... contracts) {
                Employee employee = new Employee();
                employee.setContracts(List.of(contracts));
                return employee;
        }

        @Test
        public void getStatus_OnlyContractHasEnded_ReturnsInactive() {
                Employee employee = employeeWith(contract(TODAY.minusYears(1), TODAY.minusDays(1)));

                assertEquals(EmployeeStatus.INACTIVE, employee.getStatus());
        }

        @Test
        public void getStatus_NoContracts_ReturnsInactive() {
                assertEquals(EmployeeStatus.INACTIVE, employeeWith().getStatus());
        }

        @Test
        public void getStatus_FirstContractStartedRecentlyAndActive_ReturnsNewHire() {
                Employee employee = employeeWith(contract(TODAY.minusDays(10), null));

                assertEquals(EmployeeStatus.NEW_HIRE, employee.getStatus());
        }

        @Test
        public void getStatus_FirstContractStartedOnLastDayOfNewHirePeriod_ReturnsNewHire() {
                Employee employee = employeeWith(
                                contract(TODAY.minusDays(Employee.NEW_HIRE_PERIOD_DAYS), null));

                assertEquals(EmployeeStatus.NEW_HIRE, employee.getStatus());
        }

        @Test
        public void getStatus_FirstContractStartedBeforeNewHirePeriod_ReturnsActive() {
                Employee employee = employeeWith(
                                contract(TODAY.minusDays(Employee.NEW_HIRE_PERIOD_DAYS + 1), null));

                assertEquals(EmployeeStatus.ACTIVE, employee.getStatus());
        }

        @Test
        public void getStatus_ReturningEmployeeWithNewActiveContract_ReturnsActive() {
                Employee employee = employeeWith(
                                contract(TODAY.minusYears(3), TODAY.minusYears(1)),
                                contract(TODAY.minusDays(5), null));

                assertEquals(EmployeeStatus.ACTIVE, employee.getStatus());
        }

        @Test
        public void getStatus_OnlyContractStartsInFuture_ReturnsInactive() {
                Employee employee = employeeWith(contract(TODAY.plusDays(7), null));

                assertEquals(EmployeeStatus.INACTIVE, employee.getStatus());
        }

        @Test
        public void isActive_ContractStartingInFuture_ReturnsFalse() {
                assertFalse(contract(TODAY.plusDays(1), null).isActive());
        }

        // Same startDate: the active contract is treated as the first, in either order
        @Test
        public void getStatus_TiedStartDateEndedThenOpen_ReturnsNewHire() {
                Employee employee = employeeWith(
                                contract(TODAY.minusDays(10), TODAY.minusDays(1)),
                                contract(TODAY.minusDays(10), null));

                assertEquals(EmployeeStatus.NEW_HIRE, employee.getStatus());
        }

        @Test
        public void getStatus_TiedStartDateOpenThenEnded_ReturnsNewHire() {
                Employee employee = employeeWith(
                                contract(TODAY.minusDays(10), null),
                                contract(TODAY.minusDays(10), TODAY.minusDays(1)));

                assertEquals(EmployeeStatus.NEW_HIRE, employee.getStatus());
        }
}
