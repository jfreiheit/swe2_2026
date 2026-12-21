/**
 * Baut für Tests einen Token im Format Header.Payload.Signature. Die Signatur ist nicht echt;
 * das Frontend prüft sie auch nicht, das macht nur das Backend.
 */
export function fakeToken(sub: string, role: string, expiresInSeconds = 3600): string {
  const encode = (value: object) =>
    btoa(String.fromCharCode(...new TextEncoder().encode(JSON.stringify(value))))
      .replace(/\+/g, '-')
      .replace(/\//g, '_')
      .replace(/=+$/, '');
  const exp = Math.floor(Date.now() / 1000) + expiresInSeconds;
  return `${encode({ alg: 'HS256' })}.${encode({ sub, role, exp })}.signatur`;
}
