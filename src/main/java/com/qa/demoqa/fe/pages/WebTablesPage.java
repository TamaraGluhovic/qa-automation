package com.qa.demoqa.fe.pages;

import com.qa.demoqa.config.ConfigManager;
import com.qa.demoqa.fe.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for DemoQA Web Tables ({@code /webtables}).
 */
public class WebTablesPage extends BasePage {

    private static final By ADD_BUTTON = By.id("addNewRecordButton");
    private static final By SEARCH_BOX = By.id("searchBox");
    private static final By TABLE_ROWS = By.cssSelector("table tbody tr");
    private static final By TABLE_CELLS = By.cssSelector("td");
    private static final By DELETE_ICON = By.cssSelector("span[title='Delete']");
    private static final By EDIT_ICON = By.cssSelector("span[title='Edit']");

    // Registration form modal locators
    private static final By USER_FORM = By.id("userForm");
    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By EMAIL_INPUT = By.id("userEmail");
    private static final By AGE_INPUT = By.id("age");
    private static final By SALARY_INPUT = By.id("salary");
    private static final By DEPARTMENT_INPUT = By.id("department");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By CLOSE_MODAL_BUTTON = By.cssSelector(".modal-header .btn-close, .modal-header .close");

    public WebTablesPage(WebDriver driver) {
        super(driver);
    }

    public WebTablesPage open() {
        navigateTo(ConfigManager.getWebTablesUrl());
        waitForVisibility(ADD_BUTTON);
        return this;
    }

    public WebTablesPage clickAdd() {
        click(ADD_BUTTON);
        waitForVisibility(USER_FORM);
        return this;
    }

    public WebTablesPage fillForm(String firstName, String lastName, String email,
                                  String age, String salary, String department) {
        type(FIRST_NAME_INPUT, firstName);
        type(LAST_NAME_INPUT, lastName);
        type(EMAIL_INPUT, email);
        type(AGE_INPUT, age);
        type(SALARY_INPUT, salary);
        type(DEPARTMENT_INPUT, department);
        return this;
    }

    public WebTablesPage submitForm() {
        click(SUBMIT_BUTTON);
        return this;
    }

    public void addRecord(String firstName, String lastName, String email,
                          String age, String salary, String department) {
        clickAdd();
        fillForm(firstName, lastName, email, age, salary, department);
        submitForm();
        waitForModalToClose();
    }

    public boolean waitForModalToClose() {
        return waitForInvisibility(USER_FORM);
    }

    public boolean editRecordByEmail(String email, String firstName, String department) {
        List<WebElement> rows = findElements(TABLE_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(TABLE_CELLS);
            if (cells.size() > 3 && cells.get(3).getText().trim().equalsIgnoreCase(email)) {
                WebElement editIcon = row.findElement(EDIT_ICON);
                scrollIntoView(editIcon);
                jsClick(editIcon);
                waitForVisibility(USER_FORM);
                type(FIRST_NAME_INPUT, firstName);
                type(DEPARTMENT_INPUT, department);
                submitForm();
                waitForModalToClose();
                return true;
            }
        }
        return false;
    }

    public boolean isModalOpen() {
        return isDisplayed(USER_FORM);
    }

    public void closeModal() {
        if (isModalOpen()) {
            click(CLOSE_MODAL_BUTTON);
            waitForInvisibility(USER_FORM);
        }
    }

    public boolean isFormMarkedValidated() {
        String classAttr = getAttribute(USER_FORM, "class");
        return classAttr != null && classAttr.contains("was-validated");
    }

    public boolean isFirstNameValid() {
        return isFieldValid(FIRST_NAME_INPUT);
    }

    public boolean isLastNameValid() {
        return isFieldValid(LAST_NAME_INPUT);
    }

    public boolean isEmailValid() {
        return isFieldValid(EMAIL_INPUT);
    }

    public boolean isAgeValid() {
        return isFieldValid(AGE_INPUT);
    }

    public boolean isSalaryValid() {
        return isFieldValid(SALARY_INPUT);
    }

    public boolean isDepartmentValid() {
        return isFieldValid(DEPARTMENT_INPUT);
    }

    public WebTablesPage search(String query) {
        type(SEARCH_BOX, query);
        return this;
    }

    public WebTablesPage clearSearch() {
        type(SEARCH_BOX, "");
        return this;
    }

    public boolean isTableEmpty() {
        return getVisibleRowCount() == 0;
    }

    public int getVisibleRowCount() {
        return findElements(TABLE_ROWS).size();
    }

    public List<List<String>> getAllVisibleRowsData() {
        List<WebElement> rows = findElements(TABLE_ROWS);
        List<List<String>> data = new ArrayList<>();
        for (WebElement row : rows) {
            List<String> cells = row.findElements(TABLE_CELLS).stream()
                    .map(el -> el.getText().trim())
                    .collect(Collectors.toList());
            if (!cells.isEmpty()) {
                data.add(cells);
            }
        }
        return data;
    }

    public boolean hasRecordWithEmail(String email) {
        return getAllVisibleRowsData().stream()
                .anyMatch(cells -> cells.size() > 3 && cells.get(3).equalsIgnoreCase(email));
    }

    public boolean deleteRecordByEmail(String email) {
        List<WebElement> rows = findElements(TABLE_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(TABLE_CELLS);
            if (cells.size() > 3 && cells.get(3).getText().trim().equalsIgnoreCase(email)) {
                WebElement deleteIcon = row.findElement(DELETE_ICON);
                scrollIntoView(deleteIcon);
                jsClick(deleteIcon);
                return true;
            }
        }
        return false;
    }
}
