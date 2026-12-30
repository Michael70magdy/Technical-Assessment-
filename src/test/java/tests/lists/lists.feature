@live
Feature: Personal book lists
  As a signed-in reader
  I want to manage a personal list
  So that I can keep track of books


  @personalLists @riskHigh
  Scenario Outline: Verify that removing "<removed>" from a personal list preserves "<kept>"
    And the reader opens the list test site homepage
    And the reader follows the homepage login link
    And the reader enters the list test account email
    And the reader enters the list test account password
    And the reader submits the login form
    And the reader opens My Books for the list test account
    And the reader follows the account lists link
    And the reader creates a personal list containing "<kept>" and "<removed>"
    When the saved list contains "<kept>"
    When the saved list contains "<removed>"
    And the reader removes "<removed>" from the list
    When the saved list contains "<kept>"
    When the saved list does not contain "<removed>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | kept                | removed             |
      | Pride and Prejudice | Frankenstein        |
      | Frankenstein        | Pride and Prejudice |

  @personalLists @riskHigh
  Scenario Outline: Verify that adding "<added>" to a personal list preserves "<existing>"
    And the reader opens the list test site homepage
    And the reader follows the homepage login link
    And the reader enters the list test account email
    And the reader enters the list test account password
    And the reader submits the login form
    And the reader opens My Books for the list test account
    And the reader follows the account lists link
    And the reader creates a personal list with "<existing>"
    When the saved list contains "<existing>"
    When the saved list does not contain "<added>"
    And the reader adds "<added>" to the list
    When the saved list contains "<existing>"
    When the saved list contains "<added>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | existing            | added        |
      | Pride and Prejudice | Frankenstein |

  @personalLists @riskHigh
  Scenario Outline: Verify that adding then removing "<temporary>" leaves "<existing>" on the list
    And the reader opens the list test site homepage
    And the reader follows the homepage login link
    And the reader enters the list test account email
    And the reader enters the list test account password
    And the reader submits the login form
    And the reader opens My Books for the list test account
    And the reader follows the account lists link
    And the reader creates a personal list with "<existing>"
    When the saved list contains "<existing>"
    When the saved list does not contain "<temporary>"
    And the reader adds "<temporary>" to the list
    When the saved list contains "<temporary>"
    And the reader removes "<temporary>" from the list
    When the saved list contains "<existing>"
    When the saved list does not contain "<temporary>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | existing            | temporary    |
      | Pride and Prejudice | Frankenstein |

  @personalLists @riskMedium
  Scenario Outline: Validate that submitting a new personal list without a <field> marks the field invalid
    And the reader opens the list test site homepage
    And the reader follows the homepage login link
    And the reader enters the list test account email
    And the reader enters the list test account password
    And the reader submits the login form
    And the reader opens My Books for the list test account
    And the reader follows the account lists link
    And the reader opens the new personal list form
    And the reader submits the new list form without entering a name
    When the list field "<field>" is marked invalid
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field |
      | name  |

  @personalLists @listAccess @riskHigh
  Scenario Outline: Verify that a signed-in reader can open the "<section>" section from My Books
    And the reader opens the list test site homepage
    And the reader follows the homepage login link
    And the reader enters the list test account email
    And the reader enters the list test account password
    And the reader submits the login form
    And the reader opens My Books for the list test account
    And the reader follows the account lists link
    When the account section "<section>" is visible
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | section |
      | lists   |
