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
package org.commonjava.util.jhttpc.unit;

import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.commonjava.test.http.junit4.expect.ExpectationServerWrapper;
import org.commonjava.util.jhttpc.HttpFactory;
import org.commonjava.util.jhttpc.auth.KerberosAuthenticator;
import org.commonjava.util.jhttpc.auth.MemoryPasswordManager;
import org.commonjava.util.jhttpc.auth.PasswordManager;
import org.commonjava.util.jhttpc.model.SiteConfigBuilder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;

import java.nio.charset.StandardCharsets;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;

public class KerberosAuthenticatorTest
{
    @Rule
    public ExpectationServerWrapper server = new ExpectationServerWrapper();

    @Rule
    public TestName name = new TestName();

    @Test
    public void simpleSingleGet_KerberosAuthenticator()
            throws Exception
    {
        final String path = name.getMethodName() + "/path/to/test";
        final String content = "This is a test.";

        server.expect( HttpGet.METHOD_NAME, server.formatUrl( path ), SC_OK, content );

        final PasswordManager passwords = new MemoryPasswordManager();

        try ( final HttpFactory factory = new HttpFactory( passwords, new KerberosAuthenticator( null ) ) )
        {
            assertThat( factory.getPasswordManager(), sameInstance( passwords ) );

            try ( final CloseableHttpClient client = factory.createClient( new SiteConfigBuilder( "test", server.formatUrl() ).withMaxConnections( 1 ).build() ) )
            {
                final String result = client.execute( new HttpGet( server.formatUrl( path ) ), response -> {
                    assertThat( response.getStatusLine().getStatusCode(), equalTo( SC_OK ) );
                    return new String( response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8 );
                } );

                assertThat( result, equalTo( content ) );
            }
        }
    }

}
