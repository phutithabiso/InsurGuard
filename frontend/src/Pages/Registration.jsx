
import { useState } from "react";

const registrationSteps = [
    {
        id: 1,
        title: "Personal Details",
        description: "Tell us about yourself.",
    },
    {
        id: 2,
        title: "Contact Information",
        description: "How can we reach you?",
    },
    {
        id: 3,
        title: "Identity Information",
        description: "Provide your identity details.",
    },
    {
        id: 4,
        title: "Create Account",
        description: "Secure your InsureGuard account.",
    },
];

function Registration() {
    const [currentStep, setCurrentStep] = useState(1);

    const totalSteps = registrationSteps.length;
    const currentStepDetails = registrationSteps[currentStep - 1];
    const progress = (currentStep / totalSteps) * 100;

    function handleNext() {
        if (currentStep < totalSteps) {
            setCurrentStep((previousStep) => previousStep + 1);
        }
    }

    function handleBack() {
        if (currentStep > 1) {
            setCurrentStep((previousStep) => previousStep - 1);
        }
    }

    return (
        <main className="min-h-screen bg-slate-50 flex items-center justify-center p-6">
            <section className="w-full max-w-3xl rounded-2xl bg-white p-8 shadow-lg">

                <div className="mb-8">
                    <h1 className="text-3xl font-bold text-slate-900">
                        Create Your Account
                    </h1>

                    <p className="mt-2 text-slate-500">
                        Join InsureGuard and protect what moves you.
                    </p>
                </div>

                {/* Progress Indicator */}

                <div className="mb-8">
                    <div className="mb-3 flex justify-between text-sm">
            <span className="font-semibold text-slate-700">
              Step {currentStep} of {totalSteps}
            </span>

                        <span className="text-slate-500">
              {Math.round(progress)}% completed
            </span>
                    </div>

                    <div className="h-2 w-full rounded-full bg-slate-200">
                        <div
                            className="h-2 rounded-full bg-amber-500 transition-all duration-300"
                            style={{ width: `${progress}%` }}
                        />
                    </div>
                </div>

                {/* Current Step */}

                <div className="min-h-48">
                    <h2 className="text-xl font-semibold text-slate-900">
                        {currentStepDetails.title}
                    </h2>

                    <p className="mt-2 text-slate-500">
                        {currentStepDetails.description}
                    </p>

                    <p className="mt-6 rounded-lg bg-slate-50 p-5 text-sm text-slate-600">
                        Registration form fields for this step will be implemented next.
                    </p>
                </div>

                {/* Navigation */}

                <div className="mt-8 flex items-center justify-between">

                    <button
                        type="button"
                        onClick={handleBack}
                        disabled={currentStep === 1}
                        className="rounded-lg border border-slate-300 px-6 py-3
              font-medium text-slate-700
              hover:bg-slate-100
              disabled:cursor-not-allowed disabled:opacity-40"
                    >
                        Back
                    </button>

                    <button
                        type="button"
                        onClick={handleNext}
                        disabled={currentStep === totalSteps}
                        className="rounded-lg bg-slate-900 px-6 py-3
              font-medium text-white
              hover:bg-slate-800
              disabled:cursor-not-allowed disabled:opacity-40"
                    >
                        Next Step
                    </button>

                </div>

            </section>
        </main>
    );
}

export default Registration;
