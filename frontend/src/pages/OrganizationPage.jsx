import { useState, useEffect } from "react";
import DataRow from "../components/ui/DataRow";
import Panel from "../components/ui/Panel";
import { useAuth } from "../context/AuthContext";

export default function OrganizationPage() {
  const { token } = useAuth();
  const [activeTab, setActiveTab] = useState("departments");

  const [departments, setDepartments] = useState([]);
  const [categories, setCategories] = useState([]);
  const [employees, setEmployees] = useState([]);

  // Form states
  const [deptName, setDeptName] = useState("");
  const [catName, setCatName] = useState("");
  const [catFields, setCatFields] = useState("");
  
  const headers = {
    "Content-Type": "application/json",
    "Authorization": `Bearer ${token}`
  };

  const loadData = async () => {
    try {
      const [deptRes, catRes, empRes] = await Promise.all([
        fetch("/api/organization/departments", { headers }),
        fetch("/api/organization/categories", { headers }),
        fetch("/api/employees", { headers })
      ]);
      if (deptRes.ok) setDepartments(await deptRes.json());
      if (catRes.ok) setCategories(await catRes.json());
      if (empRes.ok) setEmployees(await empRes.json());
    } catch (e) {
      console.error(e);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const createDepartment = async (e) => {
    e.preventDefault();
    await fetch("/api/organization/departments", {
      method: "POST", headers,
      body: JSON.stringify({ name: deptName, status: "ACTIVE" })
    });
    setDeptName("");
    loadData();
  };

  const createCategory = async (e) => {
    e.preventDefault();
    await fetch("/api/organization/categories", {
      method: "POST", headers,
      body: JSON.stringify({ name: catName, optionalFields: catFields })
    });
    setCatName("");
    setCatFields("");
    loadData();
  };

  const promoteEmployee = async (id, newRole) => {
    await fetch(`/api/employees/${id}/role`, {
      method: "PATCH", headers,
      body: JSON.stringify({ role: newRole })
    });
    loadData();
  };

  const assignDepartment = async (id, departmentId) => {
    await fetch(`/api/organization/employees/${id}/department`, {
      method: "PATCH", headers,
      body: JSON.stringify({ departmentId: departmentId ? Number(departmentId) : null })
    });
    loadData();
  };

  return (
    <section>
      <div style={{ display: 'flex', gap: '1rem', marginBottom: '20px', borderBottom: '1px solid #ccc', paddingBottom: '10px' }}>
        <button onClick={() => setActiveTab("departments")} style={{ fontWeight: activeTab === "departments" ? 'bold' : 'normal', background: 'none', border: 'none', cursor: 'pointer', fontSize: '16px' }}>Departments</button>
        <button onClick={() => setActiveTab("categories")} style={{ fontWeight: activeTab === "categories" ? 'bold' : 'normal', background: 'none', border: 'none', cursor: 'pointer', fontSize: '16px' }}>Asset Categories</button>
        <button onClick={() => setActiveTab("employees")} style={{ fontWeight: activeTab === "employees" ? 'bold' : 'normal', background: 'none', border: 'none', cursor: 'pointer', fontSize: '16px' }}>Employee Directory</button>
      </div>

      {activeTab === "departments" && (
        <Panel title="Department Management">
          <form onSubmit={createDepartment} style={{ display: 'flex', gap: '10px', marginBottom: '20px' }}>
            <input type="text" placeholder="New Department Name" value={deptName} onChange={e => setDeptName(e.target.value)} required style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ccc' }} />
            <button type="submit" style={{ padding: '8px 16px', background: '#3b82f6', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>Create</button>
          </form>
          {departments.map((item) => {
             const head = employees.find(e => e.id === item.headEmployeeId);
             return <DataRow key={item.id} title={item.name} meta={`Head: ${head ? head.name : 'Unassigned'}`} status={item.status} />;
          })}
        </Panel>
      )}

      {activeTab === "categories" && (
        <Panel title="Asset Category Management">
          <form onSubmit={createCategory} style={{ display: 'flex', gap: '10px', marginBottom: '20px' }}>
            <input type="text" placeholder="Category Name" value={catName} onChange={e => setCatName(e.target.value)} required style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ccc' }} />
            <input type="text" placeholder="Optional Fields (comma separated)" value={catFields} onChange={e => setCatFields(e.target.value)} style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ccc', width: '250px' }} />
            <button type="submit" style={{ padding: '8px 16px', background: '#3b82f6', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>Create</button>
          </form>
          {categories.map((item) => <DataRow key={item.id} title={item.name} meta={item.optionalFields || 'No extra fields'} status="Active" />)}
        </Panel>
      )}

      {activeTab === "employees" && (
        <Panel title="Employee Directory">
          {employees.map((item) => {
             const dept = departments.find(d => d.id === item.departmentId);
             return (
               <div key={item.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '12px', borderBottom: '1px solid #eee' }}>
                 <div>
                   <h4 style={{ margin: '0 0 4px 0' }}>{item.name}</h4>
                   <p style={{ margin: 0, fontSize: '13px', color: '#666' }}>{item.email} - {dept ? dept.name : 'No Department'}</p>
                 </div>
                 <div style={{ display: 'flex', gap: '10px', alignItems: 'center' }}>
                   <select value={item.role} onChange={(e) => promoteEmployee(item.id, e.target.value)} style={{ padding: '4px' }}>
                     <option value="EMPLOYEE">Employee</option>
                     <option value="DEPARTMENT_HEAD">Department Head</option>
                     <option value="ASSET_MANAGER">Asset Manager</option>
                     <option value="ADMIN">Admin</option>
                   </select>
                   <select value={item.departmentId || ""} onChange={(e) => assignDepartment(item.id, e.target.value)} style={{ padding: '4px' }}>
                     <option value="">Assign Dept...</option>
                     {departments.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
                   </select>
                   <span style={{ fontSize: '12px', padding: '4px 8px', background: '#e0e7ff', color: '#3730a3', borderRadius: '12px', fontWeight: 'bold' }}>{item.status}</span>
                 </div>
               </div>
             );
          })}
        </Panel>
      )}
    </section>
  );
}
