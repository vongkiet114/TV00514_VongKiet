package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class BookPage extends BasePage {

    private final By lblWelcome = By.id("welcome-user");
    private final By txtCode = By.id("code");
    private final By txtTitle = By.id("title");
    private final By txtPrice = By.id("price");
    private final By txtCopies = By.id("copies");
    private final By txtCategory = By.id("category");
    private final By btnSave = By.id("btn-save");
    private final By txtSearch = By.id("search-input");
    private final By btnSearch = By.id("btn-search");
    private final By lblSuccess = By.id("success-msg");
    private final By lblError = By.id("error-msg");
    private final By tblBook = By.id("book-table");

    public BookPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/books");
    }

    public boolean isLoaded() {
        return isDisplayed(lblWelcome) && isDisplayed(tblBook);
    }

    public String getWelcomeText() {
        return getText(lblWelcome);
    }

    public void saveBook(String code, String title, String price, String copies, String category) {
        type(txtCode, code);
        type(txtTitle, title);
        type(txtPrice, price);
        type(txtCopies, copies);
        type(txtCategory, category);
        click(btnSave);
    }

    public void updateTitleAndSave(String newTitle) {
        type(txtTitle, newTitle);
        click(btnSave);
    }

    public void clickEditByCode(String code) {
        By btnEdit = By.cssSelector("tr[data-book-code='" + code + "'] button.btn-edit");
        click(btnEdit);
    }

    public void clickDeleteByCode(String code) {
        By btnDelete = By.cssSelector("tr[data-book-code='" + code + "'] button.btn-danger");
        click(btnDelete);
    }

    public void search(String keyword) {
        type(txtSearch, keyword);
        click(btnSearch);
    }

    public String getSuccessMessage() {
        return isDisplayed(lblSuccess) ? getText(lblSuccess) : "";
    }

    public String getErrorMessage() {
        return isDisplayed(lblError) ? getText(lblError) : "";
    }

    public String getTableText() {
        return getText(tblBook);
    }
}
