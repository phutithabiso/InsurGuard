import { z } from "zod";
import { parsePhoneNumberFromString } from "libphonenumber-js";

// Accept South African local numbers or international numbers.
const phoneNumberSchema = z.string().trim().min(1, "Phone number is required.");

// Validate a phone number using its selected country.
function validatePhoneNumber(value, countryCode, ctx, fieldName) {
    if (!value || !value.trim()) {
        ctx.addIssue({
            code: "custom",
            path: [fieldName],
            message: "Phone number is required.",
        });
        return;
    }

    const phoneNumber = parsePhoneNumberFromString(
        value.trim(),
        countryCode
    );

    if (!phoneNumber || !phoneNumber.isValid()) {
        ctx.addIssue({
            code: "custom",
            path: [fieldName],
            message: `Enter a valid phone number for ${countryCode}.`,
        });
    }
}
// Validate date format, calendar validity and future dates.
const dateOfBirthSchema = z
    .string()
    .min(1, "Date of birth is required.")
    .regex(
        /^\d{4}-\d{2}-\d{2}$/,
        "Please enter a valid date."
    )
    .refine((value) => {
        const date = new Date(`${value}T00:00:00Z`);

        return (
            !Number.isNaN(date.getTime()) &&
            date.toISOString().slice(0, 10) === value
        );
    }, "Please enter a valid date.")
    .refine((value) => {
        const today = new Date();
        const localToday = [
            today.getFullYear(),
            String(today.getMonth() + 1).padStart(2, "0"),
            String(today.getDate()).padStart(2, "0"),
        ].join("-");

        return value <= localToday;
    }, "Date of birth cannot be in the future.");

// Validate the date encoded in a South African ID number
// against the full date of birth supplied in Step 1.
function getSouthAfricanIdBirthDate(idNumber, dateOfBirth) {
    if (
        !/^\d{13}$/.test(idNumber) ||
        !dateOfBirth ||
        !/^\d{4}-\d{2}-\d{2}$/.test(dateOfBirth)
    ) {
        return null;
    }

    const year = Number(dateOfBirth.slice(0, 4));
    const yearPart = Number(idNumber.slice(0, 2));
    const month = Number(idNumber.slice(2, 4));
    const day = Number(idNumber.slice(4, 6));

    // The year in the ID must match the year in Step 1.
    if (year % 100 !== yearPart) {
        return null;
    }

    const date = new Date(Date.UTC(year, month - 1, day));

    const isValidDate =
        date.getUTCFullYear() === year &&
        date.getUTCMonth() === month - 1 &&
        date.getUTCDate() === day;

    if (!isValidDate) {
        return null;
    }

    return [
        String(year).padStart(4, "0"),
        String(month).padStart(2, "0"),
        String(day).padStart(2, "0"),
    ].join("-");
}

// Validate the South African ID checksum.
function hasValidSouthAfricanIdChecksum(idNumber) {
    const digits = idNumber.split("").map(Number);

    const oddPositionSum = digits
        .filter((_, index) => index % 2 === 0)
        .slice(0, 6)
        .reduce((sum, digit) => sum + digit, 0);

    const evenPositionNumber = digits
        .filter((_, index) => index % 2 === 1)
        .join("");

    const doubledEvenNumber = String(
        Number(evenPositionNumber) * 2
    );

    const evenPositionSum = doubledEvenNumber
        .split("")
        .reduce((sum, digit) => sum + Number(digit), 0);

    return (oddPositionSum + evenPositionSum) % 10 === 0;
}

export const personalDetailsSchema = z.object({
    fullName: z
        .string()
        .trim()
        .min(2, "Full name must contain at least 2 characters.")
        .max(120, "Full name cannot exceed 120 characters."),

    dateOfBirth: dateOfBirthSchema,

    gender: z.enum(
        ["MALE", "FEMALE", "OTHER", "PREFER_NOT_TO_SAY"],
        {
            error: "Please select your gender.",
        }
    ),

    email: z
        .string()
        .trim()
        .email("Please enter a valid email address.")
        .max(254, "Email address is too long."),

    phoneNumber: z.string().trim().min(
        1,
        "Phone number is required."
    ),
    alternativePhone: z.preprocess(
        (value) =>
            typeof value === "string" && value.trim() === ""
                ? undefined
                : typeof value === "string"
                    ? value.trim()
                    : value,
        z.union([
            z.literal(undefined),
            z.string().regex(
                phoneRegex,
                "Please enter a valid alternative phone number."
            ),
        ])
    ),
    // Frontend-only country selections
    phoneCountry: z.string().length(2).default("ZA"),

    alternativePhoneCountry: z.string().length(2).default("ZA"),
});

export const registrationSchema = personalDetailsSchema
    .extend({
        // STEP 2: Address
        streetAddress: z.string().max(
            255,
            "Street address cannot exceed 255 characters."
        ),

        suburb: z.string().max(
            100,
            "Suburb cannot exceed 100 characters."
        ),

        city: z.string().max(
            100,
            "City cannot exceed 100 characters."
        ),

        province: z.string().max(
            100,
            "Province cannot exceed 100 characters."
        ),

        postalCode: z.string().max(
            20,
            "Postal code cannot exceed 20 characters."
        ),

        country: z.string().max(
            100,
            "Country cannot exceed 100 characters."
        ),

        // STEP 3: Identity
        identityType: z.enum(
            ["SOUTH_AFRICAN_ID", "PASSPORT"],
            {
                error: "Please select your identity type.",
            }
        ),

        identityNumber: z
            .string()
            .trim()
            .min(1, "Identity number is required.")
            .max(100, "Identity number cannot exceed 100 characters."),

        issuingCountry: z
            .string()
            .trim()
            .min(1, "Issuing country is required.")
            .max(100, "Issuing country cannot exceed 100 characters."),

        nationality: z
            .string()
            .trim()
            .min(1, "Nationality is required.")
            .max(100, "Nationality cannot exceed 100 characters."),
    })
    .superRefine((data, ctx) => {

// MAIN PHONE NUMBER VALIDATION
        validatePhoneNumber(
            data.phoneNumber,
            data.phoneCountry,
            ctx,
            "phoneNumber"
        );

// ALTERNATIVE PHONE NUMBER VALIDATION
        if (data.alternativePhone?.trim()) {
            const alternativePhone = parsePhoneNumberFromString(
                data.alternativePhone.trim(),
                data.alternativePhoneCountry
            );

            if (!alternativePhone || !alternativePhone.isValid()) {
                ctx.addIssue({
                    code: "custom",
                    path: ["alternativePhone"],
                    message: `Enter a valid alternative phone number for ${data.alternativePhoneCountry}.`,
                });
            }
        }
        // APPLICANT AGE ELIGIBILITY
        const applicantAge = calculateApplicantAge(data.dateOfBirth);

        if (applicantAge !== null && applicantAge < 18) {
            ctx.addIssue({
                code: "custom",
                path: ["dateOfBirth"],
                message:
                    "You must be at least 18 years old to register as an insurance applicant.",
            });
        }
        // PASSPORT VALIDATION
        if (data.identityType === "PASSPORT") {
            const passportNumber = data.identityNumber.trim();

            if (passportNumber.length < 5) {
                ctx.addIssue({
                    code: "custom",
                    path: ["identityNumber"],
                    message:
                        "Passport number must contain at least 5 characters.",
                });
            }
        }

        // SOUTH AFRICAN ID VALIDATION
        if (data.identityType === "SOUTH_AFRICAN_ID") {
            const idNumber = data.identityNumber;

            // Exactly 13 numeric digits.
            if (!/^\d{13}$/.test(idNumber)) {
                ctx.addIssue({
                    code: "custom",
                    path: ["identityNumber"],
                    message:
                        "South African ID number must contain exactly 13 digits.",
                });

                return;
            }

            // Validate the encoded date of birth.
            const idBirthDate = getSouthAfricanIdBirthDate(
                idNumber,
                data.dateOfBirth
            );

            if (!idBirthDate) {
                ctx.addIssue({
                    code: "custom",
                    path: ["identityNumber"],
                    message:
                        "The date of birth encoded in this ID number does not match your date of birth.",
                });

                return;
            }

            // Validate the checksum.
            if (!hasValidSouthAfricanIdChecksum(idNumber)) {
                ctx.addIssue({
                    code: "custom",
                    path: ["identityNumber"],
                    message:
                        "Please enter a valid South African ID number.",
                });
            }

            // South African ID issuing country must be South Africa.
            if (data.issuingCountry !== "South Africa") {
                ctx.addIssue({
                    code: "custom",
                    path: ["issuingCountry"],
                    message:
                        "A South African ID must have South Africa as its issuing country.",
                });
            }
        }
    });
// Calculate the applicant's exact age.
export function calculateApplicantAge(dateOfBirth) {
    if (!dateOfBirth || !/^\d{4}-\d{2}-\d{2}$/.test(dateOfBirth)) {
        return null;
    }

    const [year, month, day] = dateOfBirth.split("-").map(Number);

    const today = new Date();

    let age = today.getFullYear() - year;

    const birthdayHasNotOccurred =
        today.getMonth() + 1 < month ||
        (today.getMonth() + 1 === month && today.getDate() < day);

    if (birthdayHasNotOccurred) {
        age--;
    }

    return age;
}

// Determine the applicant's initial age eligibility category.
export function getAgeEligibility(dateOfBirth) {
    const age = calculateApplicantAge(dateOfBirth);

    if (age === null || age < 0) {
        return null;
    }

    if (age < 18) {
        return "NOT_ELIGIBLE";
    }

    if (age <= 19 || age >= 80) {
        return "UNDERWRITING_REVIEW";
    }

    return "STANDARD_ASSESSMENT";
}