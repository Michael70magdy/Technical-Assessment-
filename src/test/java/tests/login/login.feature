@live
Feature: Open Library login
  As a reader
  I want to sign in
  So I can access my personal books

  Scenario Outline: Login field <field> is visible
    Given the reader opens the Open Library login page
    Then the login field "<field>" is visible

    Examples:
      | field    |
      | email    |
      | password |

  Scenario Outline: Empty login marks <field> invalid
    Given the reader opens the Open Library login page
    When the reader submits the empty login form
    Then the required login field "<field>" is marked invalid

    Examples:
      | field    |
      | email    |
      | password |

  Scenario Outline: An activated reader signs in with <userAccount>
    Given an activated Open Library test account "<userAccount>" is configured
    And the reader opens the Open Library login page
    When the reader signs in with the configured account
    Then the signed-in account name matches "<userName>"

    Examples:
      | userAccount    | userName        |
      | defaultAccount | MichaelTest1234  |
