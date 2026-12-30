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
  Scenario Outline: Password visibility changes to <visibleType> and back
    Given the sign-up form is open
    When the reader toggles password visibility
    Then the password field has type "<visibleType>"
    When the reader toggles password visibility
    Then the password field has type "<hiddenType>"

    Examples:
      | visibleType | hiddenType |
      | text        | password   |

  @signupUi @live
  Scenario Outline: Existing readers can open the login page
    Given the sign-up form is open
    When the reader follows the sign-up form's log in link
    Then the page path is "<path>"

    Examples:
      | path           |
      | /account/login |

  @registration @generatedRegistration @riskMedium
  Scenario Outline: Malformed email <email> cannot be submitted
    Given unique registration details are generated
    And the reader opens the Open Library sign-up page
    When the reader submits the generated details with email "<email>"
    Then the sign-up email is marked invalid

    Examples:
      | email          |
      | not-an-email   |
      | reader@        |
      | @example.com   |
