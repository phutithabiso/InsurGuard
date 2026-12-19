
import { useState } from "react";
import { useFormContext } from "react-hook-form";

function RegisterStepFour() {
    const {
        register,
        watch,
        formState: { errors },
    } = useFormContext();

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const selectedMethod = watch("mfaMethod");

    const inputClass =
        "w-full rounded-lg border border-slate-200 bg-slate-50 px-3 py-2.5 pr-16 text-sm outline-none focus:border-teal-600 focus:bg-white focus:ring-2 focus:ring-teal-600/10";

    return (
        <div className="mx-auto w-full max-w-xl">

            {/* Heading */}
            <div className="mb-5">
                <div className="mb-2 flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-teal-700">
                    🔒
                </div>

                <h2 className="text-xl font-bold text-slate-900">
                    Account Security
                </h2>

                <p className="mt-1 text-xs text-slate-500">
                    Create your password and choose an additional
                    verification method.
                </p>
            </div>

            {/* Password */}
            <div className="mb-4">
                <label className="mb-1.5 block text-xs font-semibold text-slate-700">
                    Password
                </label>

                <div className="relative">
                    <input
                        type={showPassword ? "text" : "password"}
                        autoComplete="new-password"
                        placeholder="Enter password"
                        {...register("password")}
                        className={inputClass}
                    />

                    <button
                        type="button"
                        onClick={() => setShowPassword(!showPassword)}
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-xs font-semibold text-teal-700"
                    >
                        {showPassword ? "Hide" : "Show"}
                    </button>
                </div>

                {errors.password && (
                    <p className="mt-1 text-xs text-red-600">
                        {errors.password.message}
                    </p>
                )}
            </div>

            {/* Confirm Password */}
            <div className="mb-5">
                <label className="mb-1.5 block text-xs font-semibold text-slate-700">
                    Confirm Password
                </label>

                <div className="relative">
                    <input
                        type={showConfirmPassword ? "text" : "password"}
                        autoComplete="new-password"
                        placeholder="Confirm password"
                        {...register("confirmPassword")}
                        className={inputClass}
                    />

                    <button
                        type="button"
                        onClick={() =>
                            setShowConfirmPassword(!showConfirmPassword)
                        }
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-xs font-semibold text-teal-700"
                    >
                        {showConfirmPassword ? "Hide" : "Show"}
                    </button>
                </div>

                {errors.confirmPassword && (
                    <p className="mt-1 text-xs text-red-600">
                        {errors.confirmPassword.message}
                    </p>
                )}
            </div>

            {/* MFA */}
            <div>
                <h3 className="text-sm font-bold text-slate-900">
                    Additional Verification
                </h3>

                <p className="mb-3 mt-1 text-xs text-slate-500">
                    Choose your preferred sign-in verification method.
                </p>

                <div className="grid grid-cols-2 gap-3">

                    <label
                        className={`cursor-pointer rounded-xl border p-3 transition ${
                            selectedMethod === "EMAIL"
                                ? "border-teal-600 bg-teal-50"
                                : "border-slate-200 hover:border-teal-300"
                        }`}
                    >
                        <div className="flex items-center justify-between">
                            <span className="text-lg">✉️</span>
                            <input
                                type="radio"
                                value="EMAIL"
                                {...register("mfaMethod")}
                                className="accent-teal-700"
                            />
                        </div>

                        <p className="mt-2 text-xs font-bold text-slate-900">
                            Email OTP
                        </p>

                        <p className="mt-1 text-[11px] leading-4 text-slate-500">
                            Receive a code by email.
                        </p>
                    </label>

                    <label
                        className={`cursor-pointer rounded-xl border p-3 transition ${
                            selectedMethod === "AUTHENTICATE_APP"
                                ? "border-teal-600 bg-teal-50"
                                : "border-slate-200 hover:border-teal-300"
                        }`}
                    >
                        <div className="flex items-center justify-between">
                            <span className="text-lg">📱</span>
                            <input
                                type="radio"
                                value="AUTHENTICATE_APP"
                                {...register("mfaMethod")}
                                className="accent-teal-700"
                            />
                        </div>

                        <p className="mt-2 text-xs font-bold text-slate-900">
                            Authenticator App
                        </p>

                        <p className="mt-1 text-[11px] leading-4 text-slate-500">
                            Generate secure TOTP codes.
                        </p>
                    </label>
                </div>

                {errors.mfaMethod && (
                    <p className="mt-1 text-xs text-red-600">
                        {errors.mfaMethod.message}
                    </p>
                )}
            </div>

            {/* Email notice */}
            <div className="mt-4 flex items-start gap-2 rounded-lg bg-blue-50 p-3">
                <span className="text-sm">ⓘ</span>
                <p className="text-[11px] leading-4 text-blue-800">
                    Email verification is required. A verification link
                    will be sent after registration.
                </p>
            </div>
        </div>
    );
}

export default RegisterStepFour;
