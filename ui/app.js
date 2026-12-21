function seed() {
  if (!localStorage.accounts) {
    localStorage.accounts = JSON.stringify([
      {no:"ACC-1001", name:"John Doe",   balance:5000, status:"Verified"},
      {no:"ACC-2002", name:"Sara Ali",   balance:0,    status:"Unverified"},
      {no:"ACC-3003", name:"Omar Hassan",balance:1000, status:"Suspended"},
      {no:"ACC-4004", name:"Mona Adel",  balance:1000, status:"Closed"}]);
  }
}
function getAccounts(){ seed(); return JSON.parse(localStorage.accounts); }
function saveAccounts(a){ localStorage.accounts = JSON.stringify(a); }
function findAcc(no){ return getAccounts().find(x => x.no === no); }