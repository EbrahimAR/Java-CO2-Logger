public class StrictValidator implements DataValidator {
    @Override
    public boolean validateUserID(String userID) {

        // Must be exactly 6 digits
        return userID != null && userID.matches("\\d{6}");
    }

    @Override
    public boolean validatePostcode(String postcode) {

        // UK postcode format: AA11 1AA
        return postcode != null &&
                postcode.matches("^[A-Z]{1,2}\\d{1,2}[A-Z]?\\s?\\d[A-Z]{2}$");
    }

    @Override
    public boolean validateCO2Reading(double reading) {

        // Typical CO2: 300-2000 ppm
        return reading >= 300 && reading <= 2000;
    }
}