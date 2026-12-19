const  API_BASE_URL = "/api/v1/customers";

export  async function registerCustomers(customerData) {
    const response = await fetch(`${API_BASE_URL}/register`, {
            method: 'POST',
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
            },
            credentials: "include",
            body: JSON.stringify(customerData),
        });
    const  responseData  = await response.json().catch(()=> null);

    if(!response.ok) {
        throw new Error(
            responseData?.message ||
            `Registration failed with status ${response.status}`
        );
    }
    return responseData;
}