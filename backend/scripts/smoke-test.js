/* Run after npm start and importing SQL seed files: node scripts/smoke-test.js */
const origin=process.env.SMOKE_URL || 'http://127.0.0.1:5088';
(async () => {
  for (const [path,contentType] of [['/','application/json'],['/api/books','application/json'],['/img/book-01.jpg','image/jpeg'],['/img/book-10.jpg','image/jpeg']]) {
    const response=await fetch(origin+path);
    if(!response.ok || !(response.headers.get('content-type')||'').includes(contentType)) {
      throw Error(`${path}: HTTP ${response.status} / ${response.headers.get('content-type')}`);
    }
    if(path==='/api/books'){
      const data=await response.json();
      if(!data.success || data.books.length<10)throw Error('Missing seeded books');
    } else await response.arrayBuffer();
    console.log('PASS',path,response.status);
  }
})().catch(e=>{console.error('FAIL:',e.message);process.exitCode=1});
