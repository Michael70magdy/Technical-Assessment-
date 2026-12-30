Feature: Personal book lists
  As a signed-in reader
  I want to manage a personal list
  So that I can keep track of books

  # Local simulation by default. Live execution requires an activated test account.
  @personalLists @riskHigh
  Scenario Outline: Removing <removed> preserves <kept> in the list
    Given the reader opens the list login from the homepage
    When the reader signs in to the list test account
    And the reader opens their account lists
    When the reader creates a personal list with "<kept>"
    Then the saved list contains "<kept>"
    When the reader adds "<removed>" to the list
    Then the saved list contains "<kept>"
    And the saved list contains "<removed>"
    When the reader removes "<removed>" from the list
    Then the saved list contains "<kept>"
    And the saved list does not contain "<removed>"

    Examples:
      | kept                 | removed              |
      | Pride and Prejudice  | Frankenstein         |
      | Frankenstein         | Pride and Prejudice  |

  @personalLists @riskMedium
  Scenario Outline: A list cannot be saved without a <field>
    Given the reader opens the list login from the homepage
    When the reader signs in to the list test account
    And the reader opens their account lists
    When the reader submits a new list without a name
    Then the list field "<field>" is marked invalid

    Examples:
      | field |
      | name  |

  @personalLists @listAccess @riskHigh
  Scenario Outline: A signed-in reader can open their account lists
    Given the reader opens the list login from the homepage
    When the reader signs in to the list test account
    And the reader opens their account lists
    Then the account section "<section>" is visible

    Examples:
      | section |
      | lists   |
