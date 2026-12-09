-- Phase 3 Hardening: Update tenant_settings welcome_text, footer_text, and contact_email for NIE Mysuru (tenant_id = 1)
UPDATE tenant_settings
SET welcome_text = 'Welcome to the official Contineo Institutional Portal of The National Institute of Engineering, Mysuru (DEMO). An Autonomous Institution affiliated to VTU, Belagavi and approved by AICTE, New Delhi.',
    footer_text = 'DEMO – fictional data. Unofficial student project, not affiliated with The National Institute of Engineering, Mysuru.',
    contact_email = 'principal@nie.ac.in'
WHERE tenant_id = 1;
