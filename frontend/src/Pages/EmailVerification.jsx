
import { useEffect, useRef, useState } from "react";

import logo from "../assets/logo for InsureGuard.png";
import vehicle from "../assets/img-bg.jpeg";
import { verifyCustomerEmail } from "../Services/customerService";

function EmailVerification({ email = "", onResend }) {
    const [remainingSeconds, setRemainingSeconds] = useState(45);
    const [isResending, setIsResending] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const [isVerifying, setIsVerifying] = useState(true);
    const [isVerified, setIsVerified] = useState(false);
    const [verificationError, setVerificationError] = useState("");

    const verificationStarted = useRef(false);

    // EMAIL TOKEN VERIFICATION
    useEffect(() => {
        const token = new URLSearchParams(
            window.location.search
        ).get("token");

        if (!token) {
            setVerificationError(
                "Verification token is missing or invalid."
            );
            setIsVerifying(false);
            return;
        }

        if (verificationStarted.current) return;

        verificationStarted.current = true;

        const verifyEmail = async () => {
            try {
                await verifyCustomerEmail(token);
                setIsVerified(true);
            } catch (err) {
                setVerificationError(
                    err.message || "Email verification failed."
                );
            } finally {
                setIsVerifying(false);
            }
        };

        verifyEmail();
    }, []);

    // RESEND COUNTDOWN
    useEffect(() => {
        if (remainingSeconds <= 0) return;

        const timer = setInterval(() => {
            setRemainingSeconds((seconds) =>
                Math.max(seconds - 1, 0)
            );
        }, 1000);

        return () => clearInterval(timer);
    }, [remainingSeconds]);

    const formatTime = (seconds) => {
        const minutes = Math.floor(seconds / 60);
        const remaining = seconds % 60;

        return `${String(minutes).padStart(2, "0")}:${String(
            remaining
        ).padStart(2, "0")}`;
    };

    // RESEND VERIFICATION EMAIL
    const handleResend = async () => {
        if (!onResend || remainingSeconds > 0 || isResending) return;

        setIsResending(true);
        setMessage("");
        setError("");

        try {
            await onResend();
            setRemainingSeconds(45);
            setMessage("A new verification link has been sent.");
        } catch (err) {
            setError(
                err.message || "Unable to resend the verification email."
            );
        } finally {
            setIsResending(false);
        }
    };

    return (
        <main className="flex min-h-screen items-center justify-center bg-slate-100 p-4 sm:p-8">
            <div className="grid w-full max-w-6xl overflow-hidden rounded-3xl bg-white shadow-2xl lg:min-h-[750px] lg:grid-cols-[0.85fr_1.3fr]">

                {/* LEFT BRANDING PANEL */}
                <aside className="relative flex min-h-[420px] flex-col overflow-hidden bg-[#071e35] p-8 text-white sm:p-10 lg:min-h-full">

                    <img
                        src={vehicle}
                        alt=""
                        aria-hidden="true"
                        className="absolute inset-0 h-full w-full object-cover object-center opacity-70"
                    />

                    <div className="absolute inset-0 bg-gradient-to-b from-[#071e35] via-[#071e35]/75 to-transparent" />

                    <div className="relative z-10">
                        <img
                            src={logo}
                            alt="InsureGuard"
                            className="w-72 max-w-full object-contain object-left"
                        />
                    </div>

                    <div className="relative z-10 mt-12 lg:mt-14">
                        <h1 className="text-3xl font-bold leading-tight sm:text-4xl">
                            Verify Your Email
                        </h1>

                        <p className="mt-4 max-w-sm text-base leading-7 text-slate-100 sm:text-lg">
                            Confirm your email address to activate your
                            InsureGuard account.
                        </p>
                    </div>

                    <div className="relative z-10 mt-auto pt-12 text-sm text-white/80">
                        Drive Confidently. Live Securely.
                    </div>
                </aside>

                {/* RIGHT VERIFICATION PANEL */}
                <section className="relative flex flex-col bg-white px-6 py-8 sm:px-12 lg:px-16">

                    {/* SIGN OUT */}
                    <div className="flex justify-end">
                        <a
                            href="/login"
                            className="inline-flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-semibold text-[#123b56] transition hover:bg-slate-100"
                        >
                            Sign Out

                            <svg
                                xmlns="http://www.w3.org/2000/svg"
                                viewBox="0 0 24 24"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="2"
                                className="h-5 w-5"
                                aria-hidden="true"
                            >
                                <path d="M10 17l5-5-5-5" />
                                <path d="M15 12H3" />
                                <path d="M12 3h6a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-6" />
                            </svg>
                        </a>
                    </div>

                    {/* VERIFICATION CONTENT */}
                    <div className="mx-auto flex w-full max-w-lg flex-1 flex-col items-center justify-center py-12 text-center">

                        {/* EMAIL ICON */}
                        <div className="relative mb-7">
                            <svg
                                xmlns="http://www.w3.org/2000/svg"
                                viewBox="0 0 160 125"
                                fill="none"
                                className="h-32 w-40"
                                aria-hidden="true"
                            >
                                <defs>
                                    <linearGradient
                                        id="mailGradient"
                                        x1="0"
                                        y1="0"
                                        x2="160"
                                        y2="125"
                                    >
                                        <stop stopColor="#073b62" />
                                        <stop offset="1" stopColor="#10a6b5" />
                                    </linearGradient>
                                </defs>

                                <rect
                                    x="8"
                                    y="8"
                                    width="136"
                                    height="98"
                                    rx="17"
                                    stroke="url(#mailGradient)"
                                    strokeWidth="8"
                                />

                                <path
                                    d="M15 23L67 66C74 72 83 72 90 66L137 23"
                                    stroke="url(#mailGradient)"
                                    strokeWidth="8"
                                    strokeLinecap="round"
                                    strokeLinejoin="round"
                                />

                                <circle cx="128" cy="91" r="27" fill="#078c8e" />

                                <path
                                    d="M116 91L125 100L141 82"
                                    stroke="white"
                                    strokeWidth="6"
                                    strokeLinecap="round"
                                    strokeLinejoin="round"
                                />
                            </svg>
                        </div>

                        {/* LOADING STATE */}
                        {isVerifying && (
                            <>
                                <div className="h-10 w-10 animate-spin rounded-full border-4 border-slate-200 border-t-[#078b8d]" />

                                <h2 className="mt-6 text-3xl font-bold text-[#071e35]">
                                    Verifying Your Email
                                </h2>

                                <p className="mt-4 text-base leading-7 text-slate-600">
                                    Please wait while we securely verify
                                    your email address.
                                </p>
                            </>
                        )}

                        {/* SUCCESS STATE */}
                        {!isVerifying && isVerified && (
                            <>
                                <div className="rounded-full bg-green-100 p-4 text-green-700">
                                    <svg
                                        viewBox="0 0 24 24"
                                        fill="none"
                                        stroke="currentColor"
                                        strokeWidth="2.5"
                                        className="h-12 w-12"
                                        aria-hidden="true"
                                    >
                                        <path d="M5 12l5 5L20 7" />
                                    </svg>
                                </div>

                                <h2 className="mt-6 text-3xl font-bold text-[#071e35] sm:text-4xl">
                                    Email Verified!
                                </h2>

                                <p className="mt-5 text-base leading-7 text-slate-700">
                                    Your email address has been successfully
                                    verified.
                                </p>

                                <p className="mt-2 break-all font-semibold text-[#071e35]">
                                    {email || "Your registered email address"}
                                </p>

                                <p className="mt-4 text-sm leading-6 text-slate-600">
                                    Your email verification is complete.
                                    You can now proceed to sign in.
                                </p>

                                <a
                                    href="/login"
                                    className="mt-8 inline-flex min-h-14 w-full max-w-xs items-center justify-center rounded-xl bg-[#078b8d] px-6 py-4 font-bold text-white shadow-lg transition hover:bg-[#067477]"
                                >
                                    Continue to Sign In
                                </a>
                            </>
                        )}

                        {/* FAILURE STATE */}
                        {!isVerifying && !isVerified && verificationError && (
                            <>
                                <div className="rounded-full bg-red-100 p-4 text-red-600">
                                    <svg
                                        viewBox="0 0 24 24"
                                        fill="none"
                                        stroke="currentColor"
                                        strokeWidth="2.5"
                                        className="h-12 w-12"
                                        aria-hidden="true"
                                    >
                                        <path d="M18 6L6 18M6 6l12 12" />
                                    </svg>
                                </div>

                                <h2 className="mt-6 text-3xl font-bold text-[#071e35]">
                                    Verification Failed
                                </h2>

                                <p
                                    role="alert"
                                    className="mt-5 text-base leading-7 text-red-600"
                                >
                                    {verificationError}
                                </p>

                                <p className="mt-4 text-sm leading-6 text-slate-600">
                                    Your verification link may have expired,
                                    already been used, or may be invalid.
                                </p>
                            </>
                        )}

                        {/* WAITING FOR EMAIL STATE */}
                        {!isVerifying && !isVerified && !verificationError && (
                            <>
                                <h2 className="text-3xl font-bold text-[#071e35]">
                                    Check Your Email
                                </h2>

                                <p className="mt-5 text-base text-slate-700">
                                    We've sent a verification link to
                                </p>

                                <p className="mt-1 break-all text-lg font-bold text-[#071e35]">
                                    {email || "your registered email address"}
                                </p>

                                <p className="mt-5 text-base text-slate-700">
                                    Please check your inbox and click the
                                    verification link.
                                </p>

                                <a
                                    href="mailto:"
                                    className="mt-8 inline-flex min-h-14 w-full max-w-xs items-center justify-center rounded-xl bg-[#078b8d] px-6 py-4 font-bold text-white shadow-lg transition hover:bg-[#067477]"
                                >
                                    Open Email App
                                </a>
                            </>
                        )}

                        {/* RESEND LINK */}
                        {!isVerified && (
                            <div className="mt-6 text-sm text-slate-700 sm:text-base">
                                Didn't receive the email?{" "}

                                <button
                                    type="button"
                                    onClick={handleResend}
                                    disabled={
                                        !onResend ||
                                        remainingSeconds > 0 ||
                                        isResending ||
                                        isVerifying
                                    }
                                    className="font-semibold text-[#078b8d] transition hover:text-[#05696b] disabled:cursor-not-allowed disabled:opacity-70"
                                >
                                    {isResending
                                        ? "Sending..."
                                        : remainingSeconds > 0
                                            ? `Resend Link (${formatTime(remainingSeconds)})`
                                            : "Resend Link"}
                                </button>
                            </div>
                        )}

                        {message && (
                            <p
                                role="status"
                                className="mt-4 text-sm font-medium text-green-700"
                            >
                                {message}
                            </p>
                        )}

                        {error && (
                            <p
                                role="alert"
                                className="mt-4 text-sm font-medium text-red-600"
                            >
                                {error}
                            </p>
                        )}

                        {/* SPAM FOLDER NOTICE */}
                        {!isVerified && (
                            <div className="mt-10 flex w-full items-center justify-center gap-3 rounded-lg bg-[#078b8d] px-4 py-3 text-left text-sm text-white">
                                <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full border border-white font-bold">
                                    i
                                </span>

                                <span>
                                    Check your spam folder if you don't see
                                    the email.
                                </span>
                            </div>
                        )}
                    </div>

                    <p className="text-center text-xs text-slate-400">
                        InsureGuard • Drive Confidently. Live Securely.
                    </p>
                </section>
            </div>
        </main>
    );
}

export default EmailVerification;
