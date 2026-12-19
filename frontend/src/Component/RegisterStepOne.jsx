
import { getAgeEligibility } from "../Schema/RegisterSchema.jsx";
import { useFormContext } from "react-hook-form";
import {
    getCountries,
    getCountryCallingCode,
} from "libphonenumber-js";
function RegisterStepOne() {
    const {
        register,
        watch,
        formState: { errors },
    } = useFormContext();
    const dateOfBirth = watch("dateOfBirth");
    const ageEligibility = getAgeEligibility(dateOfBirth);
    const regionNames = new Intl.DisplayNames(["en"], {
        type: "region",
    });

    const phoneCountries = getCountries()
        .map((country) => ({
            code: country,
            name: regionNames.of(country),
            callingCode: getCountryCallingCode(country),
        }))
        .sort((a, b) => a.name.localeCompare(b.name));
    return (
        <section className="flex flex-col space-y-6">
            <div>
                <h2 className="text-2xl font-semibold text-slate-900">Personal & Contact Details</h2>
                <p className="mt-2 text-sm text-slate-500">Please provide your personal and contact information.</p>
            </div>

            {/* Form Fields */}
            <div className="flex flex-wrap gap-5">

                {/* Full Name */}
                <div className="flex w-full flex-col gap-2 md:w-[calc(50%-0.625rem)]">
                    <label htmlFor="fullName" className="text-sm font-medium text-slate-700">
                        Full Name <span className="text-red-600">*</span>
                    </label>

                    <input
                        id="fullName"
                        type="text"
                        placeholder="Enter your full legal name"
                        autoComplete="name"
                        aria-invalid={Boolean(errors.fullName)}
                        {...register("fullName")}
                        className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
                    />

                    {errors.fullName && (
                        <p className="text-sm text-red-600" role="alert">
                            {errors.fullName.message}
                        </p>
                    )}
                </div>

                {/* Email Address */}
                <div className="flex w-full flex-col gap-2 md:w-[calc(50%-0.625rem)]">
                    <label htmlFor="email" className="text-sm font-medium text-slate-700">
                        Email Address <span className="text-red-600">*</span>
                    </label>

                    <input
                        id="email"
                        type="email"
                        placeholder="example@email.com"
                        autoComplete="email"
                        aria-invalid={Boolean(errors.email)}
                        {...register("email")}
                        className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
                    />

                    {errors.email && (
                        <p className="text-sm text-red-600" role="alert">
                            {errors.email.message}
                        </p>
                    )}
                </div>

                {/* Phone Number */}
                <div className="flex w-full flex-col gap-2 md:w-[calc(50%-0.625rem)]">
                    <label htmlFor="phoneNumber" className="text-sm font-medium text-slate-700">
                        Phone Number <span className="text-red-600">*</span>
                    </label>

                    <select
                        {...register("phoneCountry")}
                        aria-label="Phone number country"
                        className="w-full rounded-lg border border-slate-300 px-4 py-3"
                    >
                        {phoneCountries.map((country) => (
                            <option key={country.code} value={country.code}>
                                {country.name} (+{country.callingCode})
                            </option>
                        ))}
                    </select>
                    <input
                        id="phoneNumber"
                        type="tel"
                        placeholder="Enter your phone number"
                        autoComplete="tel"
                        aria-invalid={Boolean(errors.phoneNumber)}
                        {...register("phoneNumber")}
                        className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
                    />

                    {errors.phoneNumber && (
                        <p className="text-sm text-red-600" role="alert">
                            {errors.phoneNumber.message}
                        </p>
                    )}
                </div>

                {/* Alternative Phone */}
                <div className="flex w-full flex-col gap-2 md:w-[calc(50%-0.625rem)]">
                    <label htmlFor="alternativePhone" className="text-sm font-medium text-slate-700">
                        Alternative Phone
                    </label>

                    <select
                        {...register("alternativePhoneCountry")}
                        aria-label="Alternative phone country"
                        className="w-full rounded-lg border border-slate-300 px-4 py-3"
                    >
                        {phoneCountries.map((country) => (
                            <option key={country.code} value={country.code}>
                                {country.name} (+{country.callingCode})
                            </option>
                        ))}
                    </select>
                    <input
                        id="alternativePhone"
                        type="tel"
                        placeholder="Enter alternative phone number"
                        autoComplete="tel"
                        aria-invalid={Boolean(errors.alternativePhone)}
                        {...register("alternativePhone")}
                        className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
                    />

                    {errors.alternativePhone && (
                        <p className="text-sm text-red-600" role="alert">
                            {errors.alternativePhone.message}
                        </p>
                    )}
                </div>

                {/* Date of Birth */}
                <div className="flex w-full flex-col gap-2 md:w-[calc(50%-0.625rem)]">
                    <label htmlFor="dateOfBirth" className="text-sm font-medium text-slate-700">
                        Date of Birth <span className="text-red-600">*</span>
                    </label>

                    <input
                        id="dateOfBirth"
                        type="date"
                        autoComplete="bday"
                        max={new Date().toISOString().split("T")[0]}
                        aria-invalid={Boolean(errors.dateOfBirth)}
                        {...register("dateOfBirth")}
                        className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
                    />

                    {errors.dateOfBirth && (
                        <p className="text-sm text-red-600" role="alert">
                            {errors.dateOfBirth.message}
                        </p>
                    )}
                    {ageEligibility === "NOT_ELIGIBLE" && (
                        <p className="text-sm text-red-600" role="alert">
                            You must be at least 18 years old to register.
                        </p>
                    )}

                    {ageEligibility === "UNDERWRITING_REVIEW" && (
                        <p className="text-sm text-amber-600" role="status">
                            Your age requires an additional insurance underwriting review.
                        </p>
                    )}

                    {ageEligibility === "STANDARD_ASSESSMENT" && (
                        <p className="text-sm text-green-600" role="status">
                            Your age qualifies for the standard eligibility assessment.
                        </p>
                    )}
                </div>

                {/* Gender */}
                <div className="flex w-full flex-col gap-2 md:w-[calc(50%-0.625rem)]">
                    <label htmlFor="gender" className="text-sm font-medium text-slate-700">
                        Gender <span className="text-red-600">*</span>
                    </label>

                    <select
                        id="gender"
                        {...register("gender")}
                        aria-invalid={Boolean(errors.gender)}
                        className="w-full rounded-lg border border-slate-300 px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
                    >
                        <option value="">Select gender</option>
                        <option value="MALE">Male</option>
                        <option value="FEMALE">Female</option>
                        <option value="OTHER">Other</option>
                        <option value="PREFER_NOT_TO_SAY">
                            Prefer not to say
                        </option>
                    </select>

                    {errors.gender && (
                        <p className="text-sm text-red-600" role="alert">
                            {errors.gender.message}
                        </p>
                    )}
                </div>

            </div>
        </section>
    );
}

export default RegisterStepOne;
