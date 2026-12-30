Feature: Open Library registration
  As a new reader
  I want to create an account
  So I can manage my personal books

  @signupUi
  Scenario Outline: Verify that toggling the sign-up password field changes its type to "<visibleType>" and back to "<hiddenType>"
    And the reader opens the registration test site homepage
    And the reader follows the homepage sign-up link
    And the reader clicks the password visibility toggle to reveal the password
    When the password field has type "<visibleType>"
    And the reader clicks the password visibility toggle to hide the password
    When the password field has type "<hiddenType>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | visibleType | hiddenType |
      | text        | password   |

  @signupUi
  Scenario Outline: Verify that following the sign-up form login link opens the "<path>" page
    And the reader opens the registration test site homepage
    And the reader follows the homepage sign-up link
    And the reader follows the sign-up form's log in link
    When the page path is "<path>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | path           |
      | /account/login |

  @registration @generatedRegistration @riskMedium
  Scenario Outline: Validate that submitting sign-up with malformed email "<email>" marks the email field invalid
    And unique registration details are generated
    And the reader opens the registration test site homepage
    And the reader follows the homepage sign-up link
    And the reader enters the generated screen name
    And the reader enters the generated registration password
    And the reader enters the invalid registration email "<email>"
    And the reader submits the sign-up form
    When the sign-up email is marked invalid
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | email        |
      | not-an-email |
      | reader@      |
      | @example.com |
