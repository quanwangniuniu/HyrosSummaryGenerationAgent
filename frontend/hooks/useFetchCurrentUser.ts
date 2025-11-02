import { useEffect } from "react";
import { useUser } from "../context/UserContext";
import { useRouter } from "next/router";


export const useFetchCurrentUser = () =>{
    const {setUser} = useUser();
    const router = useRouter();


    useEffect(()=>{

        const fetchUser = async ()=>{

            try {
                const res = await fetch("/api/auth/currentUser", { credentials: "include" });

                if (res.ok) {

                    const userData = await res.json();
                    setUser(

                        { 
                            userId: userData.userId,
                            orgId: userData.orgId,
                            email: userData.email,
                            firstname: userData.firstname,
                            lastname: userData.lastname,
                            role: userData.role,
                            bio: "THIS IS A TEST BIO FOR USER PROFILE",
                            company: userData.company,
                            phone: "THIS IS A TEST PHONE NUMBER",
                            industry: userData.industry

                        }
                    
                    ); 

                    
                    // store whatever user info you need
                    
                } 

                else {
                    setUser(null); // not logged in
                    // Only redirect if not on a public page
                    if (router.pathname !== '/index' && router.pathname !== '/login' && router.pathname !== '/signup' && router.pathname !== '/signin') {
                        router.push('/index')
                    }
                }
        } 
        
        catch (err) {
            console.error("Error fetching current user:", err);
            setUser(null);
      }

            

        };

        fetchUser();


    },[setUser, router]);
    };

