
import './App.css'
import  Registration from  './Pages/Registration.jsx';
import BrowserProtection from "./Component/BrowserProtection";


function App() {
  return (
   <section>
     <div>
         <BrowserProtection />
<Registration/>
     </div>
   </section>
  )
}

export default App
