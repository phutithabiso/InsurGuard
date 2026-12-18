
import { useState } from "react";
import { FormProvider, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import RegistrationStepOne from "../Component/RegisterStepOne";
import { personalDetailsSchema } from "../Schema/registerSchema";

const registrationSteps = [
    "Personal & Contact Details",
    "Residential Address",
    "Identity Information",
    "Account Credentials",
];

function RegisterPage() {
    const [currentStep, setCurrentStep] = useState(1);

    const methods = useForm({
        resolver: zodResolver(personalDetailsSchema),
        mode: "onTouched",
        defaultValues: {
            fullName: "",
            dateOfBirth: "",
            gender: "",
            email: "",
            phoneNumber: "",
            alternativePhone: "",
        },
    });

    const progress = (currentStep / registrationSteps.length) * 100;

    const handleNext = async () => {
        if (currentStep === 1) {
            const isStepValid = await methods.trigger([
                "fullName",
                "dateOfBirth",
                "gender",
                "email",
                "phoneNumber",
                "alternativePhone",
            ]);

            if (!isStepValid) {
                return;
            }
        }

        if (currentStep < registrationSteps.length) {
            setCurrentStep((step) => step + 1);
        }
    };

    const handleBack = () => {
        if (currentStep > 1) {
            setCurrentStep((step) => step - 1);
        }
    };

    const handleFormSubmit = (event) => {
        event.preventDefault();
    };

    return (
        <FormProvider {...methods}>
            <div className="min-h-screen bg-[#F4F6F8] px-4 py-10">
                <div className="mx-auto max-w-3xl">
                    <div className="mb-8 text-center">
                        <p className="text-sm font-semibold uppercase tracking-[0.2em] text-[#174C68]">
                            InsureGuard
                        </p>

                        <h1 className="mt-3 text-3xl font-bold text-[#102A43]">
                            Create your account
                        </h1>

                        <p className="mt-2 text-sm text-gray-600">
                            Complete the steps below to register.
                        </p>
                    </div>

                    <div className="mb-8">
                        <div className="mb-3 flex items-center justify-between gap-4">
              <span className="text-sm font-medium text-[#102A43]">
                Step {currentStep} of {registrationSteps.length}
              </span>

                            <span className="text-sm text-gray-500">
                {registrationSteps[currentStep - 1]}
              </span>
                        </div>

                        <div className="h-2 overflow-hidden rounded-full bg-gray-200">
                            <div
                                className="h-full rounded-full bg-[#D9B66F] transition-all duration-300"
                                style={{ width: `${progress}%` }}
                            />
                        </div>
                    </div>

                    <form
                        onSubmit={handleFormSubmit}
                        className="rounded-2xl bg-white p-6 shadow-sm sm:p-8"
                    >
                        {currentStep === 1 && <RegistrationStepOne />}

                        {currentStep > 1 && (
                            <div className="py-12 text-center">
                                <h2 className="text-xl font-semibold text-[#102A43]">
                                    {registrationSteps[currentStep - 1]}
                                </h2>

                                <p className="mt-2 text-sm text-gray-500">
                                    This registration step has not been implemented yet.
                                </p>
                            </div>
                        )}

                        <div className="mt-8 flex items-center justify-between border-t border-gray-100 pt-6">
                            <button
                                type="button"
                                onClick={handleBack}
                                disabled={currentStep === 1}
                                className="rounded-lg border border-gray-300 px-5 py-2.5 text-sm font-medium text-gray-700 transition hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-40"
                            >
                                Back
                            </button>

                            <button
                                type="button"
                                onClick={handleNext}
                                disabled={currentStep === registrationSteps.length}
                                className="rounded-lg bg-[#102A43] px-6 py-2.5 text-sm font-semibold text-white transition hover:bg-[#174C68] disabled:cursor-not-allowed disabled:opacity-40"
                            >
                                Continue
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </FormProvider>
    );
}

export default RegisterPage;
