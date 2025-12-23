Feature: Case Management
  As a fraud analyst
  I want to manage fraud cases
  So that I can track and resolve fraud incidents

  Scenario: Create a case from a transaction
    Given a transaction with ID "TXN-123" exists
    And the transaction has fraud score of 0.9
    When I create a case from the transaction
    Then a new case should be created with status "OPEN"
    And the case should be linked to transaction "TXN-123"

  Scenario: Assign case to analyst
    Given a case with ID "CASE-456" exists
    And an analyst with ID "USER-789" exists
    When I assign the case to the analyst
    Then the case should have assignee "USER-789"

  Scenario: Change case status
    Given a case with ID "CASE-456" exists
    When I change the case status to "UNDER_REVIEW"
    Then the case status should be "UNDER_REVIEW"

