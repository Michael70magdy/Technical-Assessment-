Feature: Personal book lists
  As a signed-in reader
  I want to manage a personal list
  So that I can keep track of books

  # IntelliJ uses the configured live account by default. CI sets -Dlists.live=false.

  @personalLists @riskHigh
  Scenario Outline: Removing "<removed>" from a saved personal list leaves "<kept>" on the list
    And the reader opens the list test site homepage
    And the reader follows the homepage login link
    And the reader enters the list test account email
    And the reader enters the list test account password
    And the reader submits the login form
    And the reader opens My Books for the list test account
    And the reader follows the account lists link
    And the reader creates a personal list containing "<kept>" and "<removed>"
    And the reader removes "<removed>" from the list
    When the saved list contains "<kept>"
    When the saved list does not contain "<removed>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | kept                | removed             |
      | Pride and Prejudice | Frankenstein        |
      | Frankenstein        | Pride and Prejudice |

  @personalLists @riskMedium
  Scenario Outline: Submitting a new personal list without a <field> marks the field invalid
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
  Scenario Outline: A signed-in reader can open the "<section>" section from My Books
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