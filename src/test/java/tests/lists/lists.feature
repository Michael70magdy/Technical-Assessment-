Feature: Personal book lists
  As a signed-in reader
  I want to manage a personal list
  So that I can keep track of books

  # Local simulation by default. Live execution requires an activated test account.
  @personalLists @riskHigh
  Scenario: Adding and removing a book preserves the rest of the list
    Given the reader opens the list login from the homepage
    When the reader signs in to the list test account
    And the reader opens their account lists
    When the reader creates a personal list with "Pride and Prejudice"
    Then the saved list contains "Pride and Prejudice"
    When the reader adds "Frankenstein" to the list
    Then the saved list contains "Pride and Prejudice"
    And the saved list contains "Frankenstein"
    When the reader removes "Frankenstein" from the list
    Then the saved list contains "Pride and Prejudice"
    And the saved list does not contain "Frankenstein"

  @personalLists @riskMedium
  Scenario: A list cannot be saved without a name
    Given the reader opens the list login from the homepage
    When the reader signs in to the list test account
    And the reader opens their account lists
    When the reader submits a new list without a name
    Then the list name is marked invalid


  @personalLists @listAccess @riskHigh
  Scenario: A signed-in reader can open their account lists
    Given the reader opens the list login from the homepage
    When the reader signs in to the list test account
    And the reader opens their account lists
    Then their account lists are visible
