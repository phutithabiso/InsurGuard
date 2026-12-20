
import { useState } from "react";
import { useFormContext } from "react-hook-form";

function RegisterStepFour() {
    const {
        register,
        formState: { errors },
    } = useFormContext();

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const inputClass =
        "w-full rounded-lg border border-slate-200 bg-slate-50 px-3 py-2.5 pr-16 text-sm outline-none focus:border-teal-600 focus:bg-white focus:ring-2 focus:ring-teal-600/10";

    return (
        <div className="mx-auto w-full max-w-xl">

            {/* HEADING */}
            <div className="mb-6">
                <div className="mb-2 flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-teal-700">
                    🔒
                </div>

                <h2 className="text-xl font-bold text-slate-900">
                    Account Security
                </h2>

                <p className="mt-1 text-xs text-slate-500">
                    Create a strong password to protect your InsureGuard account.
                </p>
            </div>

            {/* PASSWORD */}
            <div className="mb-5">
                <label
                    htmlFor="password"
                    className="mb-1.5 block text-xs font-semibold text-slate-700"
                >
                    Password
                </label>

                <div className="relative">
                    <input
                        id="password"
                        type={showPassword ? "text" : "password"}
                        autoComplete="new-password"
                        placeholder="Enter password"
                        {...register("password")}
                        className={inputClass}
                    />

                    <button
                        type="button"
                        onClick={() => setShowPassword((previous) => !previous)}
                        aria-label={showPassword ? "Hide password" : "Show password"}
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

                <p className="mt-1.5 text-[11px] text-slate-500">
                    Use at least 12 characters.
                </p>
            </div>

            {/* CONFIRM PASSWORD */}
            <div className="mb-5">
                <label
                    htmlFor="confirmPassword"
                    className="mb-1.5 block text-xs font-semibold text-slate-700"
                >
                    Confirm Password
                </label>

                <div className="relative">
                    <input
                        id="confirmPassword"
                        type={showConfirmPassword ? "text" : "password"}
                        autoComplete="new-password"
                        placeholder="Confirm your password"
                        {...register("confirmPassword")}
                        className={inputClass}
                    />

                    <button
                        type="button"
                        onClick={() =>
                            setShowConfirmPassword((previous) => !previous)
                        }
                        aria-label={
                            showConfirmPassword
                                ? "Hide confirmation password"
                                : "Show confirmation password"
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

            {/* PASSWORD GUIDANCE */}
            <div className="rounded-xl border border-slate-200 bg-slate-50 p-4">
                <h3 className="text-xs font-bold text-slate-800">
                    Password requirements
                </h3>

                <ul className="mt-2 space-y-1 text-xs text-slate-600">
                    <li>• At least 12 characters.</li>
                    <li>• No more than 128 characters.</li>
                    <li>• Your confirmation must match your password.</li>
                </ul>
            </div>

            {/* EMAIL VERIFICATION NOTICE */}
            <div className="mt-4 flex items-start gap-2 rounded-lg bg-blue-50 p-3">
                <span className="text-sm">ⓘ</span>

                <p className="text-[11px] leading-4 text-blue-800">
                    After registration, check your email for the verification
                    link. You must verify your email before signing in.
                </p>
            </div>
        </div>
    );
}

export default RegisterStepFour;
