
import { useEffect, useRef, useState } from "react";
import { FormProvider, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import image from "../assets/logo for InsureGuard.png";
import vehicles from "../assets/img-bg.jpeg";

import RegistrationStepOne from "../Component/RegisterStepOne";
import RegisterStepTwo from "../Component/RegisterStepTwo";
import RegisterStepThree from "../Component/RegisterStepThree";
import RegisterStepFour from "../Component/RegisterStepFour";

import { registrationSchema } from "../Schema/RegisterSchema";
import { registerCustomers } from "../Services/customerService";

import EmailVerification from "./EmailVerification";

const registrationSteps = [
    { id: 1, label: "Personal Details" },
    { id: 2, label: "Address" },
    { id: 3, label: "Identity" },
    { id: 4, label: "Security" },
];

function Registration() {
    const [currentStep, setCurrentStep] = useState(1);
    const [showAdminAccess, setShowAdminAccess] = useState(false);

    const [isSubmitting, setIsSubmitting] = useState(false);
    const [registrationMessage, setRegistrationMessage] = useState("");
    const [registrationError, setRegistrationError] = useState("");

    const logoClickCount = useRef(0);
    const logoClickTimeout = useRef(null);

    const [showEmailVerification, setShowEmailVerification] = useState(false);
    const [verificationEmail, setVerificationEmail] = useState("");


    useEffect(() => {
        return () => {
            if (logoClickTimeout.current) {
                clearTimeout(logoClickTimeout.current);
            }
        };
    }, []);

    const methods = useForm({
        resolver: zodResolver(registrationSchema),
        mode: "onTouched",
        defaultValues: {
            // STEP 1
            fullName: "",
            dateOfBirth: "",
            gender: "",
            email: "",
            phoneNumber: "",
            alternativePhone: "",

            // STEP 2
            streetAddress: "",
            suburb: "",
            city: "",
            province: "",
            postalCode: "",
            country: "",

            // STEP 3
            identityType: "",
            identityNumber: "",
            issuingCountry: "",
            nationality: "",

            // STEP 4
            password: "",
            confirmPassword: "",
            // mfaMethod: "",
        },
    });

    const handleNext = async () => {
        if (currentStep === 1) {
            const valid = await methods.trigger([
                "fullName",
                "dateOfBirth",
                "gender",
                "email",
                "phoneNumber",
                "alternativePhone",
            ]);

            if (!valid) return;
        }

        if (currentStep === 2) {
            const valid = await methods.trigger([
                "streetAddress",
                "suburb",
                "city",
                "province",
                "postalCode",
                "country",
            ]);

            if (!valid) return;
        }

        if (currentStep === 3) {
            const valid = await methods.trigger([
                "identityType",
                "identityNumber",
                "issuingCountry",
                "nationality",
            ]);

            if (!valid) return;
        }

        if (currentStep === 4) {
            const valid = await methods.trigger([
                "password",
                "confirmPassword",
                // "mfaMethod",
            ]);

            if (!valid) return;
        }

        setCurrentStep((step) =>
            Math.min(step + 1, registrationSteps.length)
        );
    };

    const handleLogoClick = () => {
        // Start the one-minute window on the first click.
        if (logoClickCount.current === 0) {
            logoClickTimeout.current = setTimeout(() => {
                logoClickCount.current = 0;
                logoClickTimeout.current = null;
            }, 60 * 1000);
        }

        logoClickCount.current += 1;

        // Reveal administrator access after 20 clicks.
        if (logoClickCount.current === 20) {
            clearTimeout(logoClickTimeout.current);

            logoClickCount.current = 0;
            logoClickTimeout.current = null;

            setShowAdminAccess(true);
        }
    };

    const handleBack = () => {
        setCurrentStep((step) => Math.max(step - 1, 1));
    };

    // CUSTOMER REGISTRATION
    const onSubmit = async (data) => {
        if (isSubmitting) return;

        setIsSubmitting(true);
        setRegistrationError("");
        setRegistrationMessage("");

        // Keep the email available for the success message.
        const submittedEmail = data.email.trim();

        // Only send fields accepted by CustomerRegistrationRequest.
        const customerData = {
            // Personal details
            fullName: data.fullName.trim(),
            dateOfBirth: data.dateOfBirth,
            gender: data.gender,
            email: submittedEmail,
            phoneNumber: data.phoneNumber.trim(),
            alternativePhone: data.alternativePhone?.trim() || null,

            // Residential address
            streetAddress: data.streetAddress.trim(),
            suburb: data.suburb.trim(),
            city: data.city.trim(),
            province: data.province.trim(),
            postalCode: data.postalCode.trim(),
            country: data.country.trim(),

            // Identity information
            identityType: data.identityType,
            identityNumber: data.identityNumber.trim(),
            issuingCountry: data.issuingCountry.trim(),
            nationality: data.nationality.trim(),

            // Account security
            password: data.password,
        };

        try {
            const response = await registerCustomers(customerData);

// CustomerRegistrationResponse contains customer.email.
            const registeredEmail =
                response?.customer?.email || submittedEmail;

// Keep the email and display the verification screen.
            setVerificationEmail(registeredEmail);
            setShowEmailVerification(true);

            methods.reset();
        } catch (error) {
            setRegistrationError(
                error.message || "Registration failed. Please try again."
            );
        } finally {
            setIsSubmitting(false);
        }
    };

    const isLastStep = currentStep === registrationSteps.length;
// Show email verification after successful registration.
    if (showEmailVerification) {
        return <EmailVerification email={verificationEmail} />;
    }
    return (
        <FormProvider {...methods}>
            <main className="relative isolate flex min-h-screen items-center justify-center overflow-hidden px-4 py-8 sm:px-8">

                {/* FULL-PAGE VEHICLE BACKGROUND */}
                <img
                    src={vehicles}
                    alt=""
                    aria-hidden="true"
                    decoding="async"
                    fetchPriority="high"
                    className="pointer-events-none fixed h-full w-full object-cover object-center [image-rendering:-webkit-optimize-contrast]"
                />

                {/* MAIN REGISTRATION CARD */}
                <div className="relative mx-auto grid w-full max-w-6xl overflow-hidden rounded-3xl bg-gray shadow-300 backdrop-blur-md lg:min-h-[720px] lg:grid-cols-[0.95fr_1.3fr]">

                    {/* LEFT BRANDING PANEL */}
                    <aside className="relative flex flex-col justify-between overflow-hidden border-b border-white/60 bg-white/40 p-8 text-blue-700 sm:p-10 lg:border-b-0 lg:border-r">

                        {/* LOGO */}
                        <div className="relative flex items-center justify-between gap-4">
                            <button
                                type="button"
                                onClick={handleLogoClick}
                                aria-label="InsureGuard logo"
                                className="cursor-pointer"
                            >
                                <img
                                    src={image}
                                    alt="InsureGuard logo"
                                    className="h-50 w-120 object-contain"
                                />
                            </button>

                            {showAdminAccess && (
                                <a
                                    href="/admin/login"
                                    className="mt-4 inline-block rounded-lg bg-gray-900 px-5 py-2 text-sm font-semibold text-white hover:bg-gray-700"
                                >
                                    Administrator Access
                                </a>
                            )}
                        </div>

                        {/* HEADLINE AND BENEFITS */}
                        <div className="relative z-10 my-10">
                            <h1 className="text-3xl font-bold leading-tight tracking-tight text-black sm:text-4xl">
                                Get insured and
                                <span className="block text-blue-700">
                                    drive with confidence.
                                </span>
                            </h1>

                            <p className="mt-4 max-w-sm text-sm font-medium leading-6 text-black">
                                Create your InsureGuard account in a few quick
                                steps to manage your vehicles, policies, and
                                claims from one place.
                            </p>

                            {/* TRUST FEATURES */}
                            <div className="mt-7 grid gap-3">
                                {[
                                    {
                                        title: "Fast Registration",
                                        desc: "Complete your profile in under 3 minutes",
                                    },
                                    {
                                        title: "SA ID & Passport Ready",
                                        desc: "Built for South African drivers and residents",
                                    },
                                    {
                                        title: "MFA Protected",
                                        desc: "Additional protection for your account",
                                    },
                                ].map((item) => (
                                    <div
                                        key={item.title}
                                        className="flex items-start gap-3 rounded-xl border border-white/70 bg-white/70 px-3.5 py-3 backdrop-blur-sm"
                                    >
                                        <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-blue-700 text-[10px] font-bold text-white">
                                            ✓
                                        </span>

                                        <div>
                                            <p className="text-sm font-bold text-black">
                                                {item.title}
                                            </p>

                                            <p className="text-xs text-black">
                                                {item.desc}
                                            </p>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>

                        {/* BOTTOM FOOTER */}
                        <div className="relative flex items-center justify-between border-t border-gray-600 pt-4 text-xs font-medium text-black">
                            <span>
                                © {new Date().getFullYear()} InsureGuard
                            </span>

                            <span>24/7 Support</span>
                        </div>
                    </aside>

                    {/* RIGHT REGISTRATION PANEL */}
                    <section className="flex flex-col bg-white px-6 py-9 backdrop-blur-sm sm:px-10 lg:px-12">

                        {/* STEPPER */}
                        <div className="mb-10">
                            <div className="flex items-start">
                                {registrationSteps.map((step, index) => {
                                    const completed = step.id < currentStep;
                                    const active = step.id === currentStep;

                                    return (
                                        <div
                                            key={step.id}
                                            className="flex flex-1 items-center last:flex-none"
                                        >
                                            <div className="flex flex-col items-center">
                                                <div
                                                    className={`flex h-10 w-10 items-center justify-center rounded-full text-sm font-bold transition-all duration-300 ${
                                                        completed
                                                            ? "bg-teal-700 text-white"
                                                            : active
                                                                ? "bg-teal-700 text-white ring-4 ring-teal-700/20"
                                                                : "border border-slate-200 bg-white text-slate-400"
                                                    }`}
                                                >
                                                    {completed ? "✓" : step.id}
                                                </div>

                                                <span
                                                    className={`mt-2 whitespace-nowrap text-xs font-semibold transition-colors ${
                                                        active || completed
                                                            ? "text-black"
                                                            : "text-slate-400"
                                                    }`}
                                                >
                                                    {step.label}
                                                </span>
                                            </div>

                                            {index < registrationSteps.length - 1 && (
                                                <div className="mx-2 mb-6 h-1 flex-1 overflow-hidden rounded-full bg-slate-200">
                                                    <div
                                                        className={`h-full rounded-full bg-teal-700 transition-all duration-300 ${
                                                            completed
                                                                ? "w-full"
                                                                : "w-0"
                                                        }`}
                                                    />
                                                </div>
                                            )}
                                        </div>
                                    );
                                })}
                            </div>
                        </div>

                        {/* FORM CONTENT */}
                        <form
                            onSubmit={methods.handleSubmit(onSubmit)}
                            className="flex flex-1 flex-col"
                        >

                            {/* SUCCESS MESSAGE */}
                            {registrationMessage && (
                                <div
                                    role="status"
                                    aria-live="polite"
                                    className="mb-4 rounded-lg border border-green-200 bg-green-50 px-4 py-3 text-sm text-green-700"
                                >
                                    {registrationMessage}
                                </div>
                            )}

                            {/* ERROR MESSAGE */}
                            {registrationError && (
                                <div
                                    role="alert"
                                    className="mb-4 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
                                >
                                    {registrationError}
                                </div>
                            )}

                            <div className="flex-1">
                                {currentStep === 1 && <RegistrationStepOne />}

                                {currentStep === 2 && <RegisterStepTwo />}

                                {currentStep === 3 && <RegisterStepThree />}

                                {currentStep === 4 && <RegisterStepFour />}
                            </div>

                            {/* NAVIGATION FOOTER */}
                            <div className="flex gap-4 border-t border-slate-200 pt-6 sm:flex-row sm:items-center sm:justify-between">

                                <p className="text-sm text-slate-500">
                                    Already have an account?{" "}
                                    <a
                                        href="/login"
                                        className="font-semibold text-teal-700 transition hover:text-blue-700 hover:underline"
                                    >
                                        Sign in
                                    </a>
                                </p>

                                <div className="flex items-center justify-end gap-3">
                                    {currentStep > 1 && (
                                        <button
                                            type="button"
                                            onClick={handleBack}
                                            disabled={isSubmitting}
                                            className="rounded-xl border border-slate-300 bg-white px-5 py-3 text-sm font-semibold text-[#051B2C] transition hover:border-slate-400 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
                                        >
                                            ← Back
                                        </button>
                                    )}

                                    {isLastStep ? (
                                        <button
                                            type="submit"
                                            disabled={isSubmitting}
                                            className="rounded-xl bg-teal-700 px-6 py-2.5 text-sm font-semibold text-white shadow-lg shadow-teal-700/20 transition hover:bg-teal-900 disabled:cursor-not-allowed disabled:opacity-50"
                                        >
                                            {isSubmitting
                                                ? "Creating Account..."
                                                : "Complete Registration"}
                                        </button>
                                    ) : (
                                        <button
                                            type="button"
                                            onClick={handleNext}
                                            disabled={isSubmitting}
                                            className="rounded-xl bg-teal-700 px-6 py-2.5 text-sm font-semibold text-white shadow-lg shadow-teal-700/25 transition hover:bg-blue-600 disabled:cursor-not-allowed disabled:opacity-50"
                                        >
                                            Next Step →
                                        </button>
                                    )}
                                </div>
                            </div>
                        </form>

                        {/* SUB-FOOTER */}
                        <p className="mt-6 text-center text-xs text-black">
                            InsureGuard • Drive Confidently. Live Securely.
                        </p>
                    </section>
                </div>
            </main>
        </FormProvider>
    );
}

export default Registration;
