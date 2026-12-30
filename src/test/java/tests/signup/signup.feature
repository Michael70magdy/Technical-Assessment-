Feature: Open Library registration
  As a new reader
  I want to create an account
  So I can manage my personal books

  @registration @generatedRegistration
  Scenario Outline: Confirmation matches the submitted registration details for <namePrefix>
    And unique registration details are generated with prefix "<namePrefix>"
    And the reader opens the Open Library sign-up page
    And the reader enters the generated registration details
    And the optional preferences are left unchecked
    And the reader submits the sign-up form
    When the confirmation shows the submitted name and email

    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | namePrefix |
      | Reader     |
      | BookFan    |

  @signupUi @live
  Scenario Outline: Password visibility changes to <visibleType> and back
    And the sign-up form is open
    And the reader toggles password visibility
    When the password field has type "<visibleType>"
    And the reader toggles password visibility
    When the password field has type "<hiddenType>"

    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | visibleType | hiddenType |
      | text        | password   |

  @signupUi @live
  Scenario Outline: Existing readers can open the login page
    And the sign-up form is open
    And the reader follows the sign-up form's log in link
    When the page path is "<path>"

    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | path           |
      | /account/login |

  @registration @generatedRegistration @riskMedium
  Scenario Outline: Malformed email <email> cannot be submitted
    And unique registration details are generated
    And the reader opens the Open Library sign-up page
    And the reader submits the generated details with email "<email>"
    When the sign-up email is marked invalid

    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | email          |
      | not-an-email   |
      | reader@        |
      | @example.com   |
