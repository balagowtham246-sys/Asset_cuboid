import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext();

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const [token, setToken] = useState(localStorage.getItem('jwtToken') || null);
  const [user, setUser] = useState(JSON.parse(localStorage.getItem('authUser')) || null);
  const [nav, setNav] = useState(JSON.parse(localStorage.getItem('authNav')) || []);

  const login = (jwtToken, authUser, authNav) => {
    setToken(jwtToken);
    setUser(authUser);
    setNav(authNav);
    localStorage.setItem('jwtToken', jwtToken);
    localStorage.setItem('authUser', JSON.stringify(authUser));
    localStorage.setItem('authNav', JSON.stringify(authNav));
  };

  const logout = () => {
    setToken(null);
    setUser(null);
    setNav([]);
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('authUser');
    localStorage.removeItem('authNav');
  };

  return (
    <AuthContext.Provider value={{ token, user, nav, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};
