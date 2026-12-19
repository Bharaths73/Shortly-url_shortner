import { resendVerificationEmail } from "@/Api/UserApi";
import { Button } from "@/components/ui/button";
import { useEffect, useState } from "react";

const RESEND_COOLDOWN_SECONDS = 10;

const VERIFICATION_EMAIL_KEY = "verification-email";

const RESEND_AVAILABLE_AT_KEY = "verification-resend-available-at";

function calculateRemainingSeconds() {
  const availableAt = Number(
    sessionStorage.getItem(RESEND_AVAILABLE_AT_KEY) || 0,
  );

  return Math.max(Math.ceil((availableAt - Date.now()) / 1000), 0);
}

function ResendVerificationButton({
  email,
  disabled = false,
  forceShow = false,
}) {
  /*
   * Capture visibility when the component mounts.
   * The registration page stores the verification email
   * before navigating to Login.
   */
  const [wasPendingAtMount] = useState(() =>
    Boolean(sessionStorage.getItem("verification-email")),
  );

  const visible = forceShow || wasPendingAtMount;

  const [resendAvailableAt, setResendAvailableAt] = useState(() => {
    return Number(sessionStorage.getItem(RESEND_AVAILABLE_AT_KEY) || 0);
  });

  const [remainingSeconds, setRemainingSeconds] = useState(
    calculateRemainingSeconds,
  );

  const [isResending, setIsResending] = useState(false);

  const [message, setMessage] = useState("");

  const [isError, setIsError] = useState(false);

  useEffect(() => {
    const updateCountdown = () => {
      const remaining = Math.max(
        Math.ceil((resendAvailableAt - Date.now()) / 1000),
        0,
      );

      setRemainingSeconds(remaining);
    };

    updateCountdown();

    if (resendAvailableAt <= Date.now()) {
      return;
    }

    const intervalId = window.setInterval(updateCountdown, 1000);

    return () => {
      window.clearInterval(intervalId);
    };
  }, [resendAvailableAt]);

  const startCooldown = (seconds = RESEND_COOLDOWN_SECONDS) => {
    const parsedSeconds = Number(seconds);

    const safeSeconds =
      Number.isFinite(parsedSeconds) && parsedSeconds > 0
        ? Math.ceil(parsedSeconds)
        : RESEND_COOLDOWN_SECONDS;

    const availableAt = Date.now() + safeSeconds * 1000;

    sessionStorage.setItem(RESEND_AVAILABLE_AT_KEY, String(availableAt));

    setResendAvailableAt(availableAt);
    setRemainingSeconds(safeSeconds);
  };

  const handleResend = async () => {
    const storedEmail = sessionStorage.getItem(VERIFICATION_EMAIL_KEY) || "";

    const normalizedEmail = (email || storedEmail).trim().toLowerCase();

    if (!normalizedEmail) {
      setIsError(true);
      console.log("No email provided for resending verification.",normalizedEmail);
      setMessage(
        "Enter your email address before requesting another verification email.",
      );
      return;
    }

    if (disabled || isResending || remainingSeconds > 0) {
      return;
    }

    setIsResending(true);
    setIsError(false);
    setMessage("");

    try {
      const response = await resendVerificationEmail(normalizedEmail);

      sessionStorage.setItem(VERIFICATION_EMAIL_KEY, normalizedEmail);

      startCooldown(RESEND_COOLDOWN_SECONDS);

      setMessage(
        response?.message ||
          "If the account exists and is not verified, a verification email will be sent.",
      );

      setIsError(false);
    } catch (requestError) {
      if (requestError.response?.status === 429) {
        const headerRetryAfter = Number(
          requestError.response.headers?.["retry-after"],
        );

        const bodyRetryAfter = Number(
          requestError.response.data?.retryAfterSeconds,
        );

        const retryAfter =
          headerRetryAfter > 0
            ? headerRetryAfter
            : bodyRetryAfter > 0
              ? bodyRetryAfter
              : RESEND_COOLDOWN_SECONDS;

        startCooldown(retryAfter);

        setMessage(
          requestError.response.data?.message ||
            `Please wait ${retryAfter} seconds before requesting another email.`,
        );

        setIsError(true);
      } else {
        console.error("Error resending verification email:", requestError);
        setMessage(
          "Unable to request another verification email. Please try again.",
        );

        setIsError(true);
      }
    } finally {
      setIsResending(false);
    }
  };

  if (!visible) {
    return null;
  }

  const buttonDisabled = disabled || isResending || remainingSeconds > 0;

  return (
    <div className="flex w-full flex-col items-center gap-2">
      <p className="text-sm text-muted-foreground">
        Didn&apos;t receive the verification email?
      </p>

      <Button
        type="button"
        variant="link"
        className="h-auto p-0"
        onClick={handleResend}
        disabled={buttonDisabled}
      >
        {isResending
          ? "Sending verification email…"
          : remainingSeconds > 0
            ? `Resend email in ${remainingSeconds}s`
            : "Resend verification email"}
      </Button>

      {message && (
        <p
          role={isError ? "alert" : "status"}
          aria-live="polite"
          className={
            isError
              ? "text-center text-sm text-destructive"
              : "text-center text-sm text-green-600"
          }
        >
          {message}
        </p>
      )}
    </div>
  );
}

export default ResendVerificationButton;
