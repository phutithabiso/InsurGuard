
import { useMemo } from "react";
import { useFormContext } from "react-hook-form";
import countries from "world-countries";

function RegisterStepThree() {
    const {
        register,
        watch,
        setValue,
        formState: { errors },
    } = useFormContext();

    const identityType = watch("identityType");

    // Build a sorted list of countries.
    const countryOptions = useMemo(() => {
        return countries
            .map((country) => ({
                name: country.name.common,
            }))
            .sort((a, b) => a.name.localeCompare(b.name));
    }, []);

    // Build a unique list of nationalities.

    const nationalityOptions = useMemo(() => {
        const nationalities = countries
            .map((country) => {
                const demonym = country.demonyms?.eng;
                return demonym?.m || demonym?.f;
            })
            .filter(Boolean);

        return [...new Set(nationalities)].sort((a, b) =>
            a.localeCompare(b)
        );
    }, []);


    // Handle identity type changes.
    const handleIdentityTypeChange = (event) => {
        const selectedType = event.target.value;

        if (selectedType === "SOUTH_AFRICAN_ID") {
            setValue("issuingCountry", "South Africa", {
                shouldValidate: true,
                shouldDirty: true,
            });
        }

        if (selectedType === "PASSPORT") {
            setValue("issuingCountry", "", {
                shouldValidate: true,
                shouldDirty: true,
            });
        }
    };

    return (
        <section>
            <h2 className="text-2xl font-bold text-[#051B2C]">
                Identity Verification
            </h2>

            <p className="mt-2 text-sm text-slate-500">
                Provide your identity document details.
            </p>

            {/* Identity Type */}
            <div className="mt-6">
                <label className="mb-2 block text-sm font-semibold">
                    Identity Type
                </label>

                <select
                    {...register("identityType", {
                        onChange: handleIdentityTypeChange,
                    })}
                    className="w-full rounded-xl border border-slate-300 px-4 py-3"
                    aria-invalid={Boolean(errors.identityType)}
                >
                    <option value="">Select identity type</option>
                    <option value="SOUTH_AFRICAN_ID">
                        South African ID
                    </option>
                    <option value="PASSPORT">
                        Passport
                    </option>
                </select>

                {errors.identityType && (
                    <p className="mt-1 text-sm text-red-600">
                        {errors.identityType.message}
                    </p>
                )}
            </div>

            {/* Identity Number */}
            <div className="mt-5">
                <label
                    htmlFor="identityNumber"
                    className="mb-2 block text-sm font-semibold"
                >
                    {identityType === "SOUTH_AFRICAN_ID"
                        ? "South African ID Number"
                        : identityType === "PASSPORT"
                            ? "Passport Number"
                            : "Identity Number"}
                </label>

                <input
                    id="identityNumber"
                    type="text"
                    maxLength={100}
                    {...register("identityNumber")}
                    className="w-full rounded-xl border border-slate-300 px-4 py-3"
                    aria-invalid={Boolean(errors.identityNumber)}
                />

                {errors.identityNumber && (
                    <p className="mt-1 text-sm text-red-600">
                        {errors.identityNumber.message}
                    </p>
                )}
            </div>

            {/* Issuing Country */}
            <div className="mt-5">
                <label
                    htmlFor="issuingCountry"
                    className="mb-2 block text-sm font-semibold"
                >
                    Issuing Country
                </label>

                {identityType === "SOUTH_AFRICAN_ID" ? (
                    <>
                        <input
                            id="issuingCountry"
                            type="text"
                            value="South Africa"
                            readOnly
                            {...register("issuingCountry")}
                            className="w-full rounded-xl border border-slate-300 bg-slate-100 px-4 py-3"
                            aria-invalid={Boolean(errors.issuingCountry)}
                        />
                    </>
                ) : (
                    <select
                        id="issuingCountry"
                        {...register("issuingCountry")}
                        disabled={!identityType}
                        className="w-full rounded-xl border border-slate-300 px-4 py-3 disabled:bg-slate-100"
                        aria-invalid={Boolean(errors.issuingCountry)}
                    >
                        <option value="">
                            Select issuing country
                        </option>

                        {countryOptions.map((country) => (
                            <option key={country.name} value={country.name}>
                                {country.name}
                            </option>
                        ))}
                    </select>
                )}

                {errors.issuingCountry && (
                    <p className="mt-1 text-sm text-red-600">
                        {errors.issuingCountry.message}
                    </p>
                )}
            </div>

            {/* Nationality */}
            <div className="mt-5">
                <label
                    htmlFor="nationality"
                    className="mb-2 block text-sm font-semibold"
                >
                    Nationality
                </label>

                <select
                    id="nationality"
                    {...register("nationality")}
                    className="w-full rounded-xl border border-slate-300 px-4 py-3"
                    aria-invalid={Boolean(errors.nationality)}
                >
                    <option value="">Select nationality</option>

                    {nationalityOptions.map((nationality) => (
                        <option key={nationality} value={nationality}>
                            {nationality}
                        </option>
                    ))}
                </select>

                {errors.nationality && (
                    <p className="mt-1 text-sm text-red-600">
                        {errors.nationality.message}
                    </p>
                )}
            </div>
        </section>
    );
}

export default RegisterStepThree;
