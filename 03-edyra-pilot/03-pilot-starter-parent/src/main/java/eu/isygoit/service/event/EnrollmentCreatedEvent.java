package eu.isygoit.service.event;

/**
 * An enrollment has just been created (inside the transaction that creates it). Published by the enrollment
 * service and listened to by the admissions, which close the open prospect that is this person: the enrollment is
 * the source of truth from the application on, and publishing an event keeps the two services from depending on each
 * other.
 *
 * @param tenant          tenant of the enrollment
 * @param enrollmentCode  registration number of the new enrollment
 * @param studentCode     code of the student the enrollment is for
 */
public record EnrollmentCreatedEvent(String tenant, String enrollmentCode, String studentCode) {
}
