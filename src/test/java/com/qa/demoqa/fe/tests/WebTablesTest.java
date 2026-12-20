package com.qa.demoqa.fe.tests;

import com.qa.demoqa.fe.base.BaseFeTest;
import com.qa.demoqa.fe.pages.WebTablesPage;
import com.qa.demoqa.utils.TestDataFactory;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Frontend UI tests for DemoQA Web Tables ({@code /webtables}).
 */
public class WebTablesTest extends BaseFeTest {

    @Test(groups = {"fe", "positive"}, description = "Verify a valid employee record can be added, found, edited and cleaned up.")
    public void shouldAddValidRecord() {
        String firstName = "Marko";
        String lastName = "Petrovic";
        String email = TestDataFactory.uniqueEmail("marko.petrovic");
        String age = "30";
        String salary = "120000";
        String department = "QA Engineering";

        WebTablesPage page = new WebTablesPage(getDriver()).open();
        page.addRecord(firstName, lastName, email, age, salary, department);

        page.search(email);
        List<List<String>> rows = page.getAllVisibleRowsData();

        assertThat(rows)
                .as("Exactly one row should match the newly created email")
                .hasSize(1);

        List<String> record = rows.get(0);
        assertThat(record.get(0)).isEqualTo(firstName);
        assertThat(record.get(1)).isEqualTo(lastName);
        assertThat(record.get(2)).isEqualTo(age);
        assertThat(record.get(3)).isEqualTo(email);
        assertThat(record.get(4)).isEqualTo(salary);
        assertThat(record.get(5)).isEqualTo(department);

        String updatedFirstName = "Tamara";
        String updatedDepartment = "Software QA";
        assertThat(page.editRecordByEmail(email, updatedFirstName, updatedDepartment)).isTrue();

        List<List<String>> rowsEdited = page.getAllVisibleRowsData();
        assertThat(rowsEdited)
                .as("Edited record should still be the only row matching the email")
                .hasSize(1);

        List<String> recordEdited = rowsEdited.get(0);
        assertThat(recordEdited.get(0)).isEqualTo(updatedFirstName);
        assertThat(recordEdited.get(1)).isEqualTo(lastName);
        assertThat(recordEdited.get(2)).isEqualTo(age);
        assertThat(recordEdited.get(3)).isEqualTo(email);
        assertThat(recordEdited.get(4)).isEqualTo(salary);
        assertThat(recordEdited.get(5)).isEqualTo(updatedDepartment);

        // Cleanup created record
        assertThat(page.deleteRecordByEmail(email)).isTrue();
        assertThat(page.isTableEmpty()).isTrue();
    }

    @Test(groups = {"fe", "negative"}, description = "Verify submitting an empty registration form triggers validation errors.")
    public void shouldRejectEmptyRequiredFields() {
        WebTablesPage page = new WebTablesPage(getDriver()).open();
        int initialRowCount = page.getVisibleRowCount();

        page.clickAdd().submitForm();

        assertThat(page.isModalOpen())
                .as("Modal must remain open when required fields are empty")
                .isTrue();
        assertThat(page.isFormMarkedValidated())
                .as("Form should be marked with 'was-validated' class")
                .isTrue();
        assertThat(page.isFirstNameValid()).isFalse();
        assertThat(page.isLastNameValid()).isFalse();
        assertThat(page.isEmailValid()).isFalse();
        assertThat(page.isAgeValid()).isFalse();
        assertThat(page.isSalaryValid()).isFalse();
        assertThat(page.isDepartmentValid()).isFalse();

        page.closeModal();
        assertThat(page.getVisibleRowCount()).isEqualTo(initialRowCount);
    }

    @Test(groups = {"fe", "negative"}, description = "Verify invalid email and non-numeric age/salary are rejected.")
    public void shouldRejectInvalidEmailAndNumericFields() {
        String invalidEmail = "invalid-email-format";

        WebTablesPage page = new WebTablesPage(getDriver()).open();
        int initialRowCount = page.getVisibleRowCount();

        page.clickAdd()
                .fillForm("Ana", "Jovanovic", invalidEmail, "ab", "not-a-number", "Engineering")
                .submitForm();

        assertThat(page.isModalOpen())
                .as("Modal must remain open when invalid field formats are submitted")
                .isTrue();
        assertThat(page.isFormMarkedValidated()).isTrue();
        assertThat(page.isEmailValid()).as("Email field should be invalid").isFalse();
        assertThat(page.isAgeValid()).as("Age field should be invalid").isFalse();
        assertThat(page.isSalaryValid()).as("Salary field should be invalid").isFalse();

        page.closeModal();
        assertThat(page.getVisibleRowCount()).isEqualTo(initialRowCount);
        assertThat(page.hasRecordWithEmail(invalidEmail)).isFalse();
    }

    @Test(groups = {"fe", "negative"}, description = "Verify searching for a non-existent record displays the empty table state.")
    public void shouldShowNoRowsWhenSearchingNonExistentRecord() {
        String missingQuery = "NON_EXISTENT_" + TestDataFactory.uniqueSuffix();

        WebTablesPage page = new WebTablesPage(getDriver()).open();
        page.search(missingQuery);

        assertThat(page.getVisibleRowCount()).isZero();
        assertThat(page.isTableEmpty()).isTrue();
    }
}
