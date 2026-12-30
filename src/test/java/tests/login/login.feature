@live
Feature: Open Library login
  As a reader
  I want to sign in
  So I can access my personal books

  Scenario Outline: Login field <field> is visible
    And the reader opens the Open Library login page
    When the login field "<field>" is visible

    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field    |
      | email    |
      | password |

  Scenario Outline: Verify That Required Login Fields Can't Be left Empty
    And the reader opens the Open Library login page
    And the reader submits the empty login form
    When the required login field "<field>" is marked invalid

    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field    |
      | email    |
      | password |

  Scenario Outline: An activated reader signs in with <userAccount>
    And an activated Open Library test account "<userAccount>" is configured
    And the reader opens the Open Library login page
    And the reader signs in with the configured account
    When the signed-in account name matches "<userName>"

    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | userAccount    | userName        |
      | defaultAccount | MichaelTest1234  |
