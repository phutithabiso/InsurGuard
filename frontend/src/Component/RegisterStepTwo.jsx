
import { useFormContext } from "react-hook-form";

const addressFields = [
    {
        name: "streetAddress",
        label: "Street Address",
        placeholder: "House number and street name",
        maxLength: 255,
        autoComplete: "street-address",
        fullWidth: true,
    },
    {
        name: "suburb",
        label: "Suburb",
        placeholder: "Enter your suburb",
        maxLength: 100,
        autoComplete: "address-level3",
    },
    {
        name: "city",
        label: "City",
        placeholder: "Enter your city",
        maxLength: 100,
        autoComplete: "address-level2",
    },
    {
        name: "province",
        label: "Province",
        placeholder: "Enter your province",
        maxLength: 100,
        autoComplete: "address-level1",
    },
    {
        name: "postalCode",
        label: "Postal Code",
        placeholder: "Enter your postal code",
        maxLength: 20,
        autoComplete: "postal-code",
    },
    {
        name: "country",
        label: "Country",
        placeholder: "Enter your country",
        maxLength: 100,
        autoComplete: "country-name",
    },
];

export default function RegisterStepTwo() {
    const {
        register,
        formState: { errors },
    } = useFormContext();

    return (
        <section className="flex flex-col space-y-6">

            {/* HEADING */}
            <div>
                <h2 className="text-2xl font-semibold text-slate-900">
                    Residential Address
                </h2>

                <p className="mt-2 text-sm text-slate-500">
                    Add the address where you currently live.
                </p>

                <p className="mt-1 text-xs text-slate-400">
                    Address details are optional at this stage.
                </p>
            </div>

            {/* ADDRESS FIELDS */}
            <div className="grid grid-cols-1 gap-5 md:grid-cols-2">

                {addressFields.map((field) => (
                    <div
                        key={field.name}
                        className={
                            field.fullWidth
                                ? "md:col-span-2"
                                : ""
                        }
                    >

                        {/* LABEL */}
                        <label
                            htmlFor={field.name}
                            className="text-sm font-medium text-slate-700"
                        >
                            {field.label}
                        </label>

                        {/* INPUT */}
                        <input
                            id={field.name}
                            type="text"
                            placeholder={field.placeholder}
                            maxLength={field.maxLength}
                            autoComplete={field.autoComplete}
                            aria-invalid={Boolean(errors[field.name])}
                            aria-describedby={
                                errors[field.name]
                                    ? `${field.name}-error`
                                    : undefined
                            }
                            {...register(field.name)}
                            className={`mt-2 w-full rounded-lg border px-4 py-3 text-sm outline-none transition focus:ring-2 focus:ring-blue-500 ${
                                errors[field.name]
                                    ? "border-red-500"
                                    : "border-slate-300"
                            }`}
                        />

                        {/* VALIDATION ERROR */}
                        {errors[field.name] && (
                            <p
                                id={`${field.name}-error`}
                                role="alert"
                                className="mt-1 text-sm text-red-600"
                            >
                                {errors[field.name].message}
                            </p>
                        )}
                    </div>
                ))}

            </div>
        </section>
    );
}
