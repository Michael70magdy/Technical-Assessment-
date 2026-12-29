@live
Feature: Open Library login
  As a reader
  I want to sign in
  So I can access my personal books

  Scenario: Login form is visible
    Given the reader opens the Open Library login page
    Then the email and password fields are visible

  Scenario: Empty login is rejected
    Given the reader opens the Open Library login page
    When the reader submits the empty login form
    Then a required login field is marked invalid

  Scenario Outline: An activated reader signs in with <googleAccount>
    Given an activated Open Library test account "<googleAccount>" is configured
    And the reader opens the Open Library login page
    When the reader signs in with the configured account
    Then the signed-in account name matches "<screenName>"

    Examples:
      | googleAccount  | screenName      |
      | defaultAccount | MichaelTest1234 |


