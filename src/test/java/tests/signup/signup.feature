Feature: Open Library registration
  As a new reader
  I want to create an account
  So I can manage my personal books

  @registration @generatedRegistration
  Scenario Outline: Confirmation matches the submitted registration details for <namePrefix>
    Given unique registration details are generated with prefix "<namePrefix>"
    And the reader opens the Open Library sign-up page
    When the reader enters the generated registration details
    And the optional preferences are left unchecked
    And the reader submits the sign-up form
    Then the confirmation shows the submitted name and email

    Examples:
      | namePrefix |
      | Reader     |
      | BookFan    |

  @signupUi @live
  Scenario: Password visibility can be changed
    Given the sign-up form is open
    When the reader toggles password visibility
    Then the password field has type "text"
    When the reader toggles password visibility
    Then the password field has type "password"

  @signupUi @live
  Scenario: Existing readers can open login
    Given the sign-up form is open
    When the reader follows the sign-up form's log in link
    Then the login page is open



  @registration @generatedRegistration @riskMedium
  Scenario: A malformed email cannot be submitted
    Given unique registration details are generated
    And the reader opens the Open Library sign-up page
    When the reader enters an invalid email with the generated details
    Then the sign-up email is marked invalid

