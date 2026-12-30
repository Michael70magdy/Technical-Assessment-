Feature: Personal book lists
  As a signed-in reader
  I want to manage a personal list
  So that I can keep track of books

  # IntelliJ uses the configured live account by default. CI sets -Dlists.live=false.

  Background:
    And the reader opens the list login from the homepage
    And the reader signs in to the list test account
    And the reader opens their account lists
  @personalLists @riskHigh
  Scenario Outline: Removing "<removed>" from a saved personal list leaves "<kept>" on the list
    And a personal list contains "<kept>" and "<removed>"
    And the reader removes "<removed>" from the list
    When the saved list contains "<kept>"
    When the saved list does not contain "<removed>"
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | kept                 | removed              |
      | Pride and Prejudice  | Frankenstein         |
      | Frankenstein         | Pride and Prejudice  |

  @personalLists @riskMedium
  Scenario Outline: Submitting a new personal list without a <field> marks the field invalid
    And the reader submits a new list without a name
    When the list field "<field>" is marked invalid
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | field |
      | name  |

  @personalLists @listAccess @riskHigh
  Scenario Outline: A signed-in reader can open the "<section>" section from My Books
    When the account section "<section>" is visible
    And the reader logs out if signed in
    And the browser is closed

    Examples:
      | section |
      | lists   |
