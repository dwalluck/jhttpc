/*
 * Copyright (C) 2015-2024 Red Hat, Inc. (https://github.com/Commonjava/jhttpc)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.commonjava.util.jhttpc.auth;

import org.apache.http.auth.AuthSchemeProvider;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.KerberosCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.impl.auth.SPNegoSchemeFactory;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.HttpClientBuilder;
import org.ietf.jgss.GSSCredential;

import static org.apache.http.auth.AuthScope.ANY_HOST;
import static org.apache.http.auth.AuthScope.ANY_PORT;
import static org.apache.http.auth.AuthScope.ANY_REALM;
import static org.apache.http.client.config.AuthSchemes.SPNEGO;

public class KerberosAuthenticator
        extends ClientAuthenticator
{
    private final GSSCredential gssCredential;

    private final boolean stripPort;

    private final boolean useCanonicalHostname;

    public KerberosAuthenticator( final GSSCredential gssCredential )
    {
        this( gssCredential, true, false );
    }

    public KerberosAuthenticator( final GSSCredential gssCredential, final boolean stripPort, final boolean useCanonicalHostname )
    {
        this.gssCredential = gssCredential;
        this.stripPort = stripPort;
        this.useCanonicalHostname = useCanonicalHostname;
    }

    @Override
    public HttpClientBuilder decorateClientBuilder( final HttpClientBuilder builder )
    {
        final CredentialsProvider provider = new BasicCredentialsProvider();
        provider.setCredentials( new AuthScope( ANY_HOST, ANY_PORT, ANY_REALM, SPNEGO ), new KerberosCredentials( gssCredential ) );
        return builder.setDefaultAuthSchemeRegistry(  RegistryBuilder.<AuthSchemeProvider>create().register( SPNEGO, new SPNegoSchemeFactory( stripPort, useCanonicalHostname ) ).build() ).setDefaultCredentialsProvider( provider );
    }
}
