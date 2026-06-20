function t(n,u=350){let e=null;const l=()=>{e!=null&&clearTimeout(e),e=setTimeout(()=>{e=null,n()},u)};return l.cancel=()=>{e!=null&&clearTimeout(e),e=null},l}export{t as d};
