
import { z } from "zod";

// Accept South African local numbers or international E.164 numbers.
const phoneRegex = /^\+?[0-9\s()-]{7,20}$/;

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

    phoneNumber: z
        .string()
        .trim()
        .regex(phoneRegex, "Please enter a valid phone number."),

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
});

export const registrationSchema = personalDetailsSchema.extend({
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
    //step 3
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
});


