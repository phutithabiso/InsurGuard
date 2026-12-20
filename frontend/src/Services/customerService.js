
const API_BASE_URL = "/api/v1/customers";

// CUSTOMER REGISTRATION
export async function registerCustomers(customerData) {
    const response = await fetch(`${API_BASE_URL}/register`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json",
        },
        credentials: "include",
        body: JSON.stringify(customerData),
    });

    const responseData = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(
            responseData?.message ||
            `Registration failed with status ${response.status}`
        );
    }

    return responseData;
}

// CUSTOMER EMAIL VERIFICATION
export async function verifyCustomerEmail(token) {
    if (!token) {
        throw new Error("Verification token is missing.");
    }

    const response = await fetch(
        `${API_BASE_URL}/verify-email?token=${encodeURIComponent(token)}`,
        {
            method: "POST",
            headers: {
                "Accept": "application/json",
            },
            credentials: "include",
        }
    );

    const responseMessage = await response.text();

    if (!response.ok) {
        throw new Error(
            responseMessage ||
            `Email verification failed with status ${response.status}`
        );
    }

    return responseMessage;
}
