async function callApi(name) {
    try {
        const data = await fetch("http://localhost:8080/hello", {
            method: "POST",
            body: JSON.stringify({name, message: "Hello there!" }),
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            },
            signal: AbortSignal.timeout(60000)
        })
        const jsonData = await data.json()
        if(data.status !== 200) {
            console.error("oops: ", data.status)
        }
        console.log(`received ${jsonData.response}`)
    } catch(e) {
        console.error("There was an error", e)
    }
}

const promises = []
for(let i=0; i<1000; i++) {
    const name = `Bobbz${i}`
    promises.push(callApi(name))
}

Promise.all(promises).then(() => { console.log("Done!")})