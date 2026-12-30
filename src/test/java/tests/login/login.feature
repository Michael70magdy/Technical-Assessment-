Feature: Open Library login
  As a reader
  I want to sign in
  So I can access my personal books

  Scenario Outline: The Open Library login form displays the "<field>" field
    And the reader opens the Open Library homepage
    And the reader follows the homepage login link
    When the login field "<field>" is visible
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field    |
      | email    |
      | password |

  Scenario Outline: Submitting the empty login form marks the "<field>" field invalid
    And the reader opens the Open Library homepage
    And the reader follows the homepage login link
    And the reader submits the login form without entering credentials
    When the required login field "<field>" is marked invalid
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field    |
      | email    |
      | password |

  @live
  Scenario Outline: Signing in with "<userAccount>" displays the expected account name "<userName>"
    And an activated Open Library test account "<userAccount>" is configured
    And the reader opens the Open Library homepage
    And the reader follows the homepage login link
    And the reader enters the configured login email
    And the reader enters the configured login password
    And the reader submits the login form
    And the reader opens the signed-in account identity page
    When the signed-in account name matches "<userName>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | userAccount    | userName        |
      | defaultAccount | MichaelTest1234 |
