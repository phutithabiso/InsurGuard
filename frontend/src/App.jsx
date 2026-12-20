
import "./App.css";

import Registration from "./Pages/Registration.jsx";
import EmailVerification from "./Pages/EmailVerification.jsx";
import BrowserProtection from "./Component/BrowserProtection";

function App() {
    const currentPath = window.location.pathname;

    return (
        <section>
            <div>
                <BrowserProtection />

                {currentPath === "/verify-email" ? (
                    <EmailVerification />
                ) : (
                    <Registration />
                )}
            </div>
        </section>
    );
}

export default App;
