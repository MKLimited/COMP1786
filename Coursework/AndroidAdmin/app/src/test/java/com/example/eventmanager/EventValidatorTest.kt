package com.example.eventmanager

import org.junit.Assert.*
import org.junit.Test

class EventValidatorTest {
 private fun valid(name:String="Forum",date:String="04/12/2026",email:String="",phone:String="")=EventValidator.validate(name,date,"Greenwich","Alex",EventTypes.CONFERENCE,email,phone)
 @Test fun acceptsValidRequiredFieldsAndOptionalFieldsBlank(){assertTrue(valid().isValid)}
 @Test fun rejectsBlankName(){assertEquals("name",valid(name=" ").field)}
 @Test fun rejectsInvalidCalendarDate(){assertEquals("date",valid(date="31/02/2026").field)}
 @Test fun rejectsWrongDateFormat(){assertEquals("date",valid(date="2026-12-04").field)}
 @Test fun rejectsInvalidEmailOnlyWhenProvided(){assertEquals("email",valid(email="not-an-email").field)}
 @Test fun acceptsValidEmail(){assertTrue(valid(email="events@example.com").isValid)}
 @Test fun rejectsInvalidPhoneOnlyWhenProvided(){assertEquals("phone",valid(phone="abc").field)}
 @Test fun rejectsInvalidEventStatus(){assertEquals("status",EventValidator.validate("Forum","04/12/2026","Greenwich","Alex",EventTypes.CONFERENCE,"","","Archived").field)}
}
