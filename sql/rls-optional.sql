ALTER TABLE vector_store ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_audience_isolation ON vector_store
  USING (
    metadata ->> 'tenant' = current_setting('app.tenant', true)
    AND metadata ->> 'audience' = ANY (string_to_array(current_setting('app.audiences', true), ','))
  );
