
import { useFormContext } from "react-hook-form";

function RegisterStepOne() {
    const {
        register,
        formState: { errors },
    } = useFormContext();

    const fields = [
        {
            name: "fullName",
            label: "Full Name",
            type: "text",
            placeholder: "Enter your full legal name",
            required: true,
        },
        {
            name: "email",
            label: "Email Address",
            type: "email",
            placeholder: "example@email.com",
            required: true,
        },
        {
            name: "phoneNumber",
            label: "Phone Number",
            type: "tel",
            placeholder: "+27 00 000 0000",
            required: true,
        },
        {
            name: "alternativePhone",
            label: "Alternative Phone",
            type: "tel",
            placeholder: "Alternative contact number",
            required: false,
        },
    ];

    return (
        <section className="space-y-6">
            <div>
                <h2 className="text-2xl font-semibold text-slate-900">
                    Personal & Contact Details
                </h2>
                <p className="mt-2 text-sm text-slate-500">
                    Please provide your personal and contact information.
                </p>
            </div>

            <div className="grid grid-cols-1 gap-5 md:grid-cols-2">

                {fields.map((field) => (
                    <div key={field.name} className="space-y-2">
                        <label
                            htmlFor={field.name}
                            className="block text-sm font-medium text-slate-700"
                        >
                            {field.label}
                            {field.required && (
                                <span className="ml-1 text-red-600">*</span>
                            )}
                        </label>

                        <input
                            id={field.name}
                            type={field.type}
                            placeholder={field.placeholder}
                            autoComplete={
                                field.name === "fullName"
                                    ? "name"
                                    : field.name === "email"
                                        ? "email"
                                        : "tel"
                            }
                            aria-invalid={Boolean(errors[field.name])}
                            {...register(field.name)}
                            className={`w-full rounded-lg border px-4 py-3
                outline-none focus:ring-2 focus:ring-blue-500
                ${
                                errors[field.name]
                                    ? "border-red-500"
                                    : "border-slate-300"
                            }`}
                        />

                        {errors[field.name] && (
                            <p className="text-sm text-red-600" role="alert">
                                {errors[field.name].message}
                            </p>
                        )}
                    </div>
                ))}

                <div className="space-y-2">
                    <label
                        htmlFor="dateOfBirth"
                        className="block text-sm font-medium text-slate-700"
                    >
                        Date of Birth <span className="text-red-600">*</span>
                    </label>

                    <input
                        id="dateOfBirth"
                        type="date"
                        autoComplete="bday"
                        max={new Date().toISOString().split("T")[0]}
                        aria-invalid={Boolean(errors.dateOfBirth)}
                        {...register("dateOfBirth")}
                        className={`w-full rounded-lg border px-4 py-3
              outline-none focus:ring-2 focus:ring-blue-500
              ${
                            errors.dateOfBirth
                                ? "border-red-500"
                                : "border-slate-300"
                        }`}
                    />

                    {errors.dateOfBirth && (
                        <p className="text-sm text-red-600" role="alert">
                            {errors.dateOfBirth.message}
                        </p>
                    )}
                </div>

                <div className="space-y-2">
                    <label
                        htmlFor="gender"
                        className="block text-sm font-medium text-slate-700"
                    >
                        Gender <span className="text-red-600">*</span>
                    </label>

                    <select
                        id="gender"
                        {...register("gender")}
                        aria-invalid={Boolean(errors.gender)}
                        className={`w-full rounded-lg border px-4 py-3
              outline-none focus:ring-2 focus:ring-blue-500
              ${
                            errors.gender
                                ? "border-red-500"
                                : "border-slate-300"
                        }`}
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
