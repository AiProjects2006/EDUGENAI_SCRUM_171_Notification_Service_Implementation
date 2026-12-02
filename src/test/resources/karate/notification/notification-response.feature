Feature: Notification API response validation

Background:
  * url baseUrl
  * def eventId = 'karate-s10-response-' + java.util.UUID.randomUUID().toString()
  * def recipientId = 'karate-s10-response-' + java.util.UUID.randomUUID().toString()

Scenario: Validate accepted, retrieved, and read notification response types
  Given path 'api', 'notifications', 'test'
  And request
    """
    {
      "eventId": "#(eventId)",
      "eventType": "KARATE_RESPONSE_TEST",
      "recipientId": "#(recipientId)",
      "subject": "Karate response test",
      "message": "Validate notification response fields"
    }
    """
  When method post
  Then status 202
  And match response.status == '#string'
  And match response.eventId == eventId
  And match response.message == '#string'

  Given path 'api', 'notifications', recipientId
  When method get
  Then status 200
  And match response == '#[1]'
  And match response[0].id == '#number'
  And match response[0].eventId == eventId
  And match response[0].eventType == 'KARATE_RESPONSE_TEST'
  And match response[0].recipientId == recipientId
  And match response[0].subject == 'Karate response test'
  And match response[0].message == 'Validate notification response fields'
  And match response[0].createdAt == '#string'
  And match response[0].read == '#boolean'
  * def notificationId = response[0].id

  Given path 'api', 'notifications', notificationId, 'read'
  And param recipientId = recipientId
  When method patch
  Then status 200
  And match response.id == notificationId
  And match response.read == true
