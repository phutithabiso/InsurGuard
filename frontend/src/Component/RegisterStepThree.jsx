
import { useFormContext } from "react-hook-form";

function RegisterStepThree() {
    const {
        register,
        watch,
        formState: { errors },
    } = useFormContext();

    const identityType = watch("identityType");

    const fields = [
        {
            name: "identityNumber",
            label:
                identityType === "SOUTH_AFRICAN_ID"
                    ? "South African ID Number"
                    : "Passport Number",
            type: "text",
            maxLength: 100,
        },
        {
            name: "issuingCountry",
            label: "Issuing Country",
            type: "text",
            maxLength: 100,
        },
        {
            name: "nationality",
            label: "Nationality",
            type: "text",
            maxLength: 100,
        },
    ];

    return (
        <section>
            <h2 className="text-2xl font-bold text-[#051B2C]">
                Identity Verification
            </h2>

            <p className="mt-2 text-sm text-slate-500">
                Provide your identity document details.
            </p>

            <div className="mt-6">
                <label className="mb-2 block text-sm font-semibold">
                    Identity Type
                </label>

                <select
                    {...register("identityType")}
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

            {fields.map((field) => (
                <div className="mt-5" key={field.name}>
                    <label
                        htmlFor={field.name}
                        className="mb-2 block text-sm font-semibold"
                    >
                        {field.label}
                    </label>

                    <input
                        id={field.name}
                        type={field.type}
                        maxLength={field.maxLength}
                        {...register(field.name)}
                        className="w-full rounded-xl border border-slate-300 px-4 py-3"
                        aria-invalid={Boolean(errors[field.name])}
                    />

                    {errors[field.name] && (
                        <p className="mt-1 text-sm text-red-600">
                            {errors[field.name].message}
                        </p>
                    )}
                </div>
            ))}
        </section>
    );
}

export default RegisterStepThree;
