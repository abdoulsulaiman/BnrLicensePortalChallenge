export const institutions = [
  { id: 1, name: 'Rwanda Commercial Bank', type: 'Commercial Bank', country: 'Rwanda', status: 'Active', reg_number: 'RCB-2020-001', contact: 'info@rcb.rw', created_at: '2020-03-15' },
  { id: 2, name: 'Kigali Microfinance Ltd', type: 'Microfinance', country: 'Rwanda', status: 'Pending', reg_number: 'KML-2024-045', contact: 'info@kml.rw', created_at: '2024-03-20' },
  { id: 3, name: 'Bank of East Africa - RW', type: 'Commercial Bank', country: 'Rwanda', status: 'Active', reg_number: 'BEA-2019-003', contact: 'rw@bea.com', created_at: '2019-07-10' },
  { id: 4, name: 'Umwalimu Savings Bank', type: 'Savings Bank', country: 'Rwanda', status: 'Suspended', reg_number: 'USB-2021-012', contact: 'info@usb.rw', created_at: '2021-11-22' },
  { id: 5, name: 'Digital Finance Rwanda', type: 'Digital Bank', country: 'Rwanda', status: 'Active', reg_number: 'DFR-2023-007', contact: 'hello@dfr.rw', created_at: '2023-06-01' },
  { id: 6, name: 'Agri Credit Rwanda', type: 'Credit Institution', country: 'Rwanda', status: 'Active', reg_number: 'ACR-2022-009', contact: 'info@acr.rw', created_at: '2022-02-14' },
]

export const roles = [
  { id: 1, name: 'Admin', description: 'Full system access', permissions: ['create', 'read', 'update', 'delete', 'approve', 'review'] },
  { id: 2, name: 'Institution User', description: 'Submit and manage applications for their institution', permissions: ['create', 'read', 'update'] },
  { id: 3, name: 'Reviewer', description: 'Review submitted applications and compliance', permissions: ['read', 'update', 'review'] },
  { id: 4, name: 'Approver', description: 'Final approval authority for applications', permissions: ['read', 'approve'] },
]

export const users = [
  { id: 1, name: 'Jean Pierre Habimana', email: 'jp.habimana@rcb.rw', role: 'Admin', institution_id: null, institution: 'BNR (Regulator)', status: 'Active', last_login: '2024-05-01 08:30' },
  { id: 2, name: 'Marie Claire Uwimana', email: 'mc.uwimana@rcb.rw', role: 'Institution User', institution_id: 1, institution: 'Rwanda Commercial Bank', status: 'Active', last_login: '2024-04-30 14:15' },
  { id: 3, name: 'Patrick Nkurunziza', email: 'p.nkurunziza@bnr.rw', role: 'Reviewer', institution_id: null, institution: 'BNR (Regulator)', status: 'Active', last_login: '2024-05-01 09:00' },
  { id: 4, name: 'Agnes Mukamana', email: 'a.mukamana@bnr.rw', role: 'Approver', institution_id: null, institution: 'BNR (Regulator)', status: 'Active', last_login: '2024-04-29 16:45' },
  { id: 5, name: 'David Nsengimana', email: 'd.nsengimana@kml.rw', role: 'Institution User', institution_id: 2, institution: 'Kigali Microfinance Ltd', status: 'Active', last_login: '2024-04-28 10:30' },
  { id: 6, name: 'Claudine Ingabire', email: 'c.ingabire@bnr.rw', role: 'Reviewer', institution_id: null, institution: 'BNR (Regulator)', status: 'Inactive', last_login: '2024-03-15 11:20' },
  { id: 7, name: 'Eric Mugabo', email: 'e.mugabo@bea.com', role: 'Institution User', institution_id: 3, institution: 'Bank of East Africa - RW', status: 'Active', last_login: '2024-04-27 13:00' },
  { id: 8, name: 'Solange Umubyeyi', email: 's.umubyeyi@acr.rw', role: 'Institution User', institution_id: 6, institution: 'Agri Credit Rwanda', status: 'Active', last_login: '2024-04-30 09:45' },
]

export const applications = [
  { id: 1, ref_number: 'APP-2024-001', institution_id: 1, institution: 'Rwanda Commercial Bank', type: 'New Banking License', status: 'Approved', submitted_at: '2024-01-20', updated_at: '2024-02-20', reviewer: 'Patrick Nkurunziza', approver: 'Agnes Mukamana', description: 'Application for new commercial banking license to expand retail operations nationwide.' },
  { id: 2, ref_number: 'APP-2024-002', institution_id: 2, institution: 'Kigali Microfinance Ltd', type: 'Microfinance License', status: 'Under Review', submitted_at: '2024-03-25', updated_at: '2024-03-27', reviewer: 'Patrick Nkurunziza', approver: null, description: 'Microfinance institution license application for community lending services.' },
  { id: 3, ref_number: 'APP-2024-003', institution_id: 3, institution: 'Bank of East Africa - RW', type: 'License Renewal', status: 'Pending Documents', submitted_at: '2024-04-01', updated_at: '2024-04-03', reviewer: null, approver: null, description: 'Annual license renewal for 2024 operations.' },
  { id: 4, ref_number: 'APP-2024-004', institution_id: 5, institution: 'Digital Finance Rwanda', type: 'Digital Banking License', status: 'Submitted', submitted_at: '2024-04-15', updated_at: '2024-04-15', reviewer: null, approver: null, description: 'Digital-only banking license for fintech operations and mobile money services.' },
  { id: 5, ref_number: 'APP-2024-005', institution_id: 4, institution: 'Umwalimu Savings Bank', type: 'License Amendment', status: 'Rejected', submitted_at: '2024-02-10', updated_at: '2024-02-25', reviewer: 'Claudine Ingabire', approver: 'Agnes Mukamana', description: 'License amendment to add new branch operations in Northern Province.' },
  { id: 6, ref_number: 'APP-2024-006', institution_id: 6, institution: 'Agri Credit Rwanda', type: 'License Renewal', status: 'Compliance Check', submitted_at: '2024-04-20', updated_at: '2024-04-22', reviewer: 'Patrick Nkurunziza', approver: null, description: 'Annual renewal with scope expansion to include agricultural bonds.' },
]

export const workflowHistory = [
  { id: 1, application_id: 1, ref: 'APP-2024-001', from_status: null, to_status: 'Submitted', user: 'Marie Claire Uwimana', role: 'Institution User', notes: 'Application submitted for review', created_at: '2024-01-20 09:15' },
  { id: 2, application_id: 1, ref: 'APP-2024-001', from_status: 'Submitted', to_status: 'Under Review', user: 'Patrick Nkurunziza', role: 'Reviewer', notes: 'Application received and assigned for review', created_at: '2024-01-22 10:05' },
  { id: 3, application_id: 1, ref: 'APP-2024-001', from_status: 'Under Review', to_status: 'Compliance Check', user: 'Patrick Nkurunziza', role: 'Reviewer', notes: 'Initial review complete, forwarding for compliance verification', created_at: '2024-02-05 14:30' },
  { id: 4, application_id: 1, ref: 'APP-2024-001', from_status: 'Compliance Check', to_status: 'Approved', user: 'Agnes Mukamana', role: 'Approver', notes: 'All requirements satisfied. License approved effective 2024-03-01.', created_at: '2024-02-20 16:00' },
  { id: 5, application_id: 2, ref: 'APP-2024-002', from_status: null, to_status: 'Submitted', user: 'David Nsengimana', role: 'Institution User', notes: 'Application submitted', created_at: '2024-03-25 08:45' },
  { id: 6, application_id: 2, ref: 'APP-2024-002', from_status: 'Submitted', to_status: 'Under Review', user: 'Patrick Nkurunziza', role: 'Reviewer', notes: 'Assigned for review — AML documentation to be verified', created_at: '2024-03-27 09:00' },
  { id: 7, application_id: 5, ref: 'APP-2024-005', from_status: null, to_status: 'Submitted', user: 'Eric Mugabo', role: 'Institution User', notes: 'Amendment application submitted', created_at: '2024-02-10 11:00' },
  { id: 8, application_id: 5, ref: 'APP-2024-005', from_status: 'Submitted', to_status: 'Under Review', user: 'Claudine Ingabire', role: 'Reviewer', notes: 'Assigned for review', created_at: '2024-02-12 10:30' },
  { id: 9, application_id: 5, ref: 'APP-2024-005', from_status: 'Under Review', to_status: 'Rejected', user: 'Agnes Mukamana', role: 'Approver', notes: 'Missing Q4 2023 financial statements and AML compliance documents.', created_at: '2024-02-25 11:20' },
  { id: 10, application_id: 6, ref: 'APP-2024-006', from_status: null, to_status: 'Submitted', user: 'Solange Umubyeyi', role: 'Institution User', notes: 'Renewal application submitted', created_at: '2024-04-20 08:00' },
  { id: 11, application_id: 6, ref: 'APP-2024-006', from_status: 'Submitted', to_status: 'Compliance Check', user: 'Patrick Nkurunziza', role: 'Reviewer', notes: 'Moved directly to compliance — documentation is complete', created_at: '2024-04-22 13:15' },
]

export const documents = [
  { id: 1, application_id: 1, ref: 'APP-2024-001', name: 'Certificate_of_Incorporation.pdf', type: 'Legal Document', size: '2.4 MB', uploaded_by: 'Marie Claire Uwimana', status: 'Verified', created_at: '2024-01-20' },
  { id: 2, application_id: 1, ref: 'APP-2024-001', name: 'Financial_Statements_2023.pdf', type: 'Financial Document', size: '5.1 MB', uploaded_by: 'Marie Claire Uwimana', status: 'Verified', created_at: '2024-01-20' },
  { id: 3, application_id: 1, ref: 'APP-2024-001', name: 'Business_Plan_2024.pdf', type: 'Business Document', size: '3.8 MB', uploaded_by: 'Marie Claire Uwimana', status: 'Verified', created_at: '2024-01-21' },
  { id: 4, application_id: 1, ref: 'APP-2024-001', name: 'AML_Policy.pdf', type: 'Compliance Document', size: '1.9 MB', uploaded_by: 'Marie Claire Uwimana', status: 'Verified', created_at: '2024-01-21' },
  { id: 5, application_id: 2, ref: 'APP-2024-002', name: 'Registration_Certificate.pdf', type: 'Legal Document', size: '1.2 MB', uploaded_by: 'David Nsengimana', status: 'Pending Review', created_at: '2024-03-25' },
  { id: 6, application_id: 2, ref: 'APP-2024-002', name: 'AML_Compliance_Policy.pdf', type: 'Compliance Document', size: '4.5 MB', uploaded_by: 'David Nsengimana', status: 'Pending Review', created_at: '2024-03-26' },
  { id: 7, application_id: 4, ref: 'APP-2024-004', name: 'Technology_Architecture.pdf', type: 'Technical Document', size: '7.2 MB', uploaded_by: 'Jean Pierre Habimana', status: 'Pending Review', created_at: '2024-04-15' },
  { id: 8, application_id: 4, ref: 'APP-2024-004', name: 'Cybersecurity_Policy.pdf', type: 'Compliance Document', size: '3.1 MB', uploaded_by: 'Jean Pierre Habimana', status: 'Pending Review', created_at: '2024-04-15' },
  { id: 9, application_id: 6, ref: 'APP-2024-006', name: 'Annual_Report_2023.pdf', type: 'Financial Document', size: '6.8 MB', uploaded_by: 'Solange Umubyeyi', status: 'Pending Review', created_at: '2024-04-20' },
]

export const auditLogs = [
  { id: 1, user: 'Marie Claire Uwimana', action: 'CREATE', entity: 'Application', entity_id: 'APP-2024-001', details: 'New banking license application created', ip_address: '196.20.45.12', created_at: '2024-01-20 09:15:32' },
  { id: 2, user: 'Marie Claire Uwimana', action: 'UPLOAD', entity: 'Document', entity_id: 'DOC-001', details: 'Certificate of Incorporation uploaded', ip_address: '196.20.45.12', created_at: '2024-01-20 09:30:45' },
  { id: 3, user: 'Patrick Nkurunziza', action: 'UPDATE', entity: 'Application', entity_id: 'APP-2024-001', details: 'Status changed: Submitted → Under Review', ip_address: '196.20.44.05', created_at: '2024-01-22 10:05:12' },
  { id: 4, user: 'Patrick Nkurunziza', action: 'UPDATE', entity: 'Application', entity_id: 'APP-2024-001', details: 'Status changed: Under Review → Compliance Check', ip_address: '196.20.44.05', created_at: '2024-02-05 14:30:00' },
  { id: 5, user: 'Agnes Mukamana', action: 'APPROVE', entity: 'Application', entity_id: 'APP-2024-001', details: 'Application approved — license issued', ip_address: '196.20.44.06', created_at: '2024-02-20 16:00:00' },
  { id: 6, user: 'David Nsengimana', action: 'CREATE', entity: 'Application', entity_id: 'APP-2024-002', details: 'New microfinance license application created', ip_address: '196.20.46.20', created_at: '2024-03-25 08:45:10' },
  { id: 7, user: 'Agnes Mukamana', action: 'REJECT', entity: 'Application', entity_id: 'APP-2024-005', details: 'Application rejected: Insufficient documentation', ip_address: '196.20.44.06', created_at: '2024-02-25 11:20:35' },
  { id: 8, user: 'Jean Pierre Habimana', action: 'CREATE', entity: 'User', entity_id: 'USR-008', details: 'New user account created for Solange Umubyeyi', ip_address: '196.20.44.01', created_at: '2024-04-19 08:00:00' },
  { id: 9, user: 'Solange Umubyeyi', action: 'CREATE', entity: 'Application', entity_id: 'APP-2024-006', details: 'License renewal application submitted', ip_address: '196.20.47.33', created_at: '2024-04-20 08:00:00' },
  { id: 10, user: 'Patrick Nkurunziza', action: 'UPDATE', entity: 'Application', entity_id: 'APP-2024-006', details: 'Status changed: Submitted → Compliance Check', ip_address: '196.20.44.05', created_at: '2024-04-22 13:15:00' },
]

export const complianceReviews = [
  { id: 1, application_id: 1, ref: 'APP-2024-001', reviewer: 'Patrick Nkurunziza', category: 'AML/CFT Compliance', findings: 'All AML policies are in place and meet BNR requirements. No red flags detected.', status: 'Passed', risk_level: 'Low', created_at: '2024-02-08' },
  { id: 2, application_id: 1, ref: 'APP-2024-001', reviewer: 'Patrick Nkurunziza', category: 'Capital Adequacy', findings: 'Capital adequacy ratio is 22%, exceeding the minimum requirement of 15%.', status: 'Passed', risk_level: 'Low', created_at: '2024-02-10' },
  { id: 3, application_id: 1, ref: 'APP-2024-001', reviewer: 'Patrick Nkurunziza', category: 'Corporate Governance', findings: 'Board composition meets regulatory standards. Independent directors are in place.', status: 'Passed', risk_level: 'Low', created_at: '2024-02-12' },
  { id: 4, application_id: 2, ref: 'APP-2024-002', reviewer: 'Patrick Nkurunziza', category: 'AML/CFT Compliance', findings: 'AML policy requires updates to align with 2024 BNR standards. Minor gaps found.', status: 'In Progress', risk_level: 'Medium', created_at: '2024-04-02' },
  { id: 5, application_id: 5, ref: 'APP-2024-005', reviewer: 'Claudine Ingabire', category: 'Financial Statements', findings: 'Financial statements are incomplete — Q4 2023 data is missing.', status: 'Failed', risk_level: 'High', created_at: '2024-02-18' },
  { id: 6, application_id: 6, ref: 'APP-2024-006', reviewer: 'Patrick Nkurunziza', category: 'Capital Adequacy', findings: 'Capital ratio under review — awaiting latest balance sheet confirmation.', status: 'In Progress', risk_level: 'Medium', created_at: '2024-04-23' },
]
