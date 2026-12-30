@live
Feature: Open Library login
  As a reader
  I want to sign in
  So I can access my personal books

  Scenario Outline: The Open Library login form displays the "<field>" field
    And the reader opens the Open Library login page
    When the login field "<field>" is visible
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field    |
      | email    |
      | password |

  Scenario Outline: Submitting the empty login form marks the "<field>" field invalid
    And the reader opens the Open Library login page
    And the reader submits the empty login form
    When the required login field "<field>" is marked invalid
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field    |
      | email    |
      | password |

  Scenario Outline: Signing in with "<userAccount>" displays the expected account name "<userName>"
    And an activated Open Library test account "<userAccount>" is configured
    And the reader opens the Open Library login page
    And the reader signs in with the configured account
    When the signed-in account name matches "<userName>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | userAccount    | userName        |
      | defaultAccount | MichaelTest1234  |
