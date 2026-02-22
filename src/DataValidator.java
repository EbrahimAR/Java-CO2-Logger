public interface DataValidator {

    // Validate user ID
    boolean validateUserID(String userID);

    // Validate postcode
    boolean validatePostcode(String postcode);

    // Validate CO2 reading
    boolean validateCO2Reading(double reading);

    // Return true if all fields are valid
    default boolean validateAll(String userID, String postcode, double reading) {
        return validateUserID(userID) &&
                validatePostcode(postcode) &&
                validateCO2Reading(reading);
    }
}