@ui
Feature: Google Search Functionality
  As a user
  I want to search for information on Google
  So that I can find relevant results

  Background:
    Given I am on the Google homepage

  @smoke
  Scenario: Basic Google search
    When I search for "Selenium WebDriver"
    Then I should see search results
    And I should see search results containing "Selenium"

  @data-driven
  Scenario Outline: Large dataset search tests
    When I search for "<searchTerm>"
    Then I should see search results
    And I should see search results containing "<expectedResult>"
    And the search results should be relevant to "<searchTerm>"

    Examples:
      | searchTerm        | expectedResult |
      | Selenium          | Selenium       |
      | TestNG            | TestNG         |
      | Cucumber          | Cucumber       |
      | REST API          | API            |
      | Database Testing  | Database       |
      | Mobile Testing    | Mobile         |
      | Performance Test  | Performance    |
      | Security Testing  | Security       |
      | DevOps            | DevOps         |
      | Cloud Computing   | Cloud          |
      | Artificial Intelligence | AI      |
      | Machine Learning  | Machine        |
      | Data Science      | Data           |
      | Web Development   | Web            |
      | Mobile Apps       | Mobile         |
      | UI/UX Design      | Design         |
      | Agile Methodology | Agile          |
      | CI/CD Pipeline    | Pipeline       |
      | Docker            | Docker         |
      | Kubernetes        | Kubernetes     |

  @integration
  Scenario: Complete search workflow
    Given I am on the Google homepage
    When I enter "Automation Framework" in the search box
    Then the search box should contain "Automation Framework"
    When I click the search button
    Then I should see search results
    And I should see search results containing "Automation"
    And I should see at least 3 search results
    When I click on search result number 2
    Then the URL should contain "automation"
